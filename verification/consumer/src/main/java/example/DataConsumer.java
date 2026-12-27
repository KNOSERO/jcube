package example;

import com.querydsl.core.types.EntityPath;
import com.ravcube.jcube.data.config.BlazeConfig;
import com.ravcube.jcube.data.entity.EntityClass;
import com.ravcube.jcube.data.repository.GenericRepository;
import com.ravcube.jcube.data.service.GenericService;

interface DataConsumer<T extends EntityClass<Long>> extends GenericRepository<T, Long> {
    Class<?> CONFIGURATION = BlazeConfig.class;
}

abstract class DataService<T extends EntityClass<Long>, Q extends EntityPath<T>>
        extends GenericService<T, Q, Long> {
}
