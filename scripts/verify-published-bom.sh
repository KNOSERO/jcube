#!/usr/bin/env bash
set -euo pipefail

boot="${1:?Podaj wersję Spring Boot}"
cloud="${2:?Podaj wersję Spring Cloud}"
repo="$(pwd)/build/compatibility-repository"

./gradlew --parallel --max-workers=4 --build-cache --no-configuration-cache publishToMavenLocal \
  "-Dmaven.repo.local=$repo" -PreleaseVersion=1.2.3 \
  "-PspringBootVersion=$boot" "-PspringCloudVersion=$cloud"

python3 - "$repo" <<'PY'
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET
import zipfile

repo = Path(sys.argv[1])
ns = {"m": "http://maven.apache.org/POM/4.0.0"}
poms = list((repo / "com/ravcube/jcube").rglob("*.pom"))
assert poms, "Brak opublikowanych POM"
for pom in poms:
    if "com/ravcube/jcube/lib/" in pom.as_posix() and pom.name == "common-1.2.3.pom":
        continue
    for dependency in ET.parse(pom).getroot().findall(".//m:dependency", ns):
        assert dependency.findtext("m:version", namespaces=ns), f"Brak wersji w {pom}"
        group = dependency.findtext("m:groupId", namespaces=ns) or ""
        artifact = dependency.findtext("m:artifactId", namespaces=ns)
        assert not (group.startswith("com.ravcube.jcube.lib.") and artifact == "common"), \
            f"Nieopublikowana zależność common w {pom}"
bom = ET.parse(repo / "com/ravcube/jcube/bom/1.2.3/bom-1.2.3.pom").getroot()
dependencies = bom.findall("m:dependencyManagement/m:dependencies/m:dependency", ns)
assert dependencies, "Pusty BOM"
assert not any(
    (dep.findtext("m:groupId", namespaces=ns) or "").startswith("com.ravcube.jcube.lib.")
    and dep.findtext("m:artifactId", namespaces=ns) == "common"
    for dep in dependencies
), "BOM zawiera osobny moduł common"
for common in Path("lib").glob("*/common/src/main"):
    family = common.parts[1]
    jar = repo / f"com/ravcube/jcube/lib/{family}/api/1.2.3/api-1.2.3.jar"
    with zipfile.ZipFile(jar) as archive:
        entries = set(archive.namelist())
        for source in common.rglob("*"):
            if source.suffix not in {".java", ".kt"}:
                continue
            package = re.search(r"^package\s+([\w.]+)", source.read_text(encoding="utf-8"), re.M)
            assert package, f"Brak pakietu: {source}"
            entry = package[1].replace(".", "/") + "/" + source.stem + ".class"
            assert entry in entries, f"Brak {entry} w {jar}"
test_modules = {"awaitility", "common", "elasticsearch", "eureka", "kafka",
                "keycloak", "postgresql", "redis"}
managed_tests = {
    dep.findtext("m:artifactId", namespaces=ns)
    for dep in dependencies
    if dep.findtext("m:groupId", namespaces=ns) == "com.ravcube.jcube.test"
}
assert test_modules <= managed_tests, f"Brak modułów testowych w BOM: {test_modules - managed_tests}"
for module in test_modules:
    directory = repo / f"com/ravcube/jcube/test/{module}/1.2.3"
    assert (directory / f"{module}-1.2.3.pom").is_file(), f"Brak POM: {module}"
    assert (directory / f"{module}-1.2.3.jar").is_file(), f"Brak JAR: {module}"
print(f"Sprawdzono {len(poms)} POM")
PY

for metadata in gradle maven; do
  options=()
  if [[ "$metadata" == maven ]]; then options+=("-PuseMavenPom=true"); fi
  ./gradlew --no-configuration-cache -p verification/consumer verifySpringSelection \
    "-PjcubeRepository=$repo" "-PspringBootVersion=$boot" "-PspringCloudVersion=$cloud" "${options[@]}"
done

maven_settings=()
if [[ "${GITHUB_ACTIONS:-}" == "true" ]]; then
  maven_settings=(-s gradle/ci-maven-settings.xml)
fi

mvn -B "${maven_settings[@]}" -f verification/maven-consumer/pom.xml "-Dmaven.repo.local=$repo" \
  "-DspringBootVersion=$boot" "-DspringCloudVersion=$cloud" \
  compile dependency:tree "-DoutputFile=$(pwd)/build/maven-consumer/dependencies.txt"

python3 - "$repo" "$boot" <<'PY'
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

repo, boot = Path(sys.argv[1]), sys.argv[2]
pom = repo / f"org/springframework/boot/spring-boot-dependencies/{boot}/spring-boot-dependencies-{boot}.pom"
ns = {"m": "http://maven.apache.org/POM/4.0.0"}
expected = ET.parse(pom).findtext("m:properties/m:spring-framework.version", namespaces=ns)
tree = Path("build/maven-consumer/dependencies.txt").read_text(encoding="utf-8")
actual = re.findall(r"org\.springframework:spring-context:jar:([^:\s]+):", tree)
assert expected and actual == [expected], f"Spring Context: oczekiwano {expected}, wybrano {actual}"
print(f"Maven wybrał Spring Context {expected}")
PY
