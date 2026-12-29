const path = require('path');

module.exports = {
  title: 'JCube',
  tagline: 'Biblioteki integracyjne dla aplikacji Spring.',
  i18n: {
    defaultLocale: 'pl',
    locales: ['pl'],
  },
  url: process.env.DOCS_URL || 'https://jcube.ravcube.com',
  baseUrl: process.env.DOCS_BASE_URL || '/',
  markdown: {
    mermaid: true,
  },
  themes: ['@docusaurus/theme-mermaid'],
  clientModules: [require.resolve('d3-transition')],
  organizationName: 'KNOSERO',
  projectName: 'jcube',
  onBrokenLinks: 'warn',
  onBrokenMarkdownLinks: 'warn',
  presets: [
    [
      'classic',
      {
        docs: {
          path: path.resolve(__dirname, '..', 'docs'),
          routeBasePath: '/',
          sidebarPath: require.resolve('./sidebars.js'),
        },
        blog: false,
        theme: {
          customCss: require.resolve('./src/css/custom.css'),
        },
      },
    ],
  ],
  themeConfig: {
    navbar: {
      title: 'JCube',
      items: [
        {to: '/', label: 'Dokumentacja', position: 'left'},
      ],
    },
    footer: {
      style: 'dark',
      links: [
        {
          title: 'Dokumentacja',
          items: [
            {label: 'Jak zacząć', to: '/'},
            {label: 'Data', to: '/libraries/data'},
            {label: 'Event', to: '/libraries/event'},
            {label: 'Stream', to: '/libraries/stream'},
          ],
        },
      ],
    },
    prism: {
      additionalLanguages: ['java', 'kotlin', 'powershell'],
    },
  },
};
