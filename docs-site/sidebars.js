const modulePage = (label, id, items) => ({
  type: 'category',
  label,
  link: {type: 'doc', id},
  items,
});

module.exports = {
  docs: [
    modulePage('Jak zacząć', 'index', ['getting-started/versions']),
    modulePage('Data', 'libraries/data', [
      'libraries/data/entities',
      'libraries/data/repositories',
      'libraries/data/generation',
      'libraries/data/queries',
      'libraries/data/views',
      'libraries/data/auditing',
    ]),
    modulePage('Cache', 'libraries/cache', [
      'libraries/cache/operations',
      'libraries/cache/redis',
    ]),
    modulePage('Event', 'libraries/event', [
      'libraries/event/communication',
      'libraries/event/transactions',
      'libraries/event/kafka',
      modulePage('Outbox', 'libraries/outbox', ['libraries/outbox/configuration']),
    ]),
    modulePage('Search', 'libraries/search', [
      'libraries/search/repositories',
      'libraries/search/queries',
    ]),
    modulePage('Stream', 'libraries/stream', [
      'libraries/stream/refresh',
      'libraries/stream/sse',
      'libraries/stream/configuration',
      'libraries/pubsub',
    ]),
    modulePage('Logger', 'libraries/logger', ['libraries/logger/usage']),
    modulePage('Security', 'libraries/security', [
      'libraries/security/jwt',
      'libraries/idempotency',
      'libraries/fault-tolerance',
    ]),
    modulePage('Eureka', 'libraries/eureka', ['libraries/eureka/configuration']),
  ],
};
