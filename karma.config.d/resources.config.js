config.files.push({ pattern: 'kotlin/**/*', served: true, watched: false, included: false });
config.proxies['/'] = "/base/kotlin/";
config.set({
  customHeaders: [
    {
      match: '.*.js', // Match all .js files
      name: 'Cross-Origin-Opener-Policy',
      value: 'same-origin'
    },
    {
      match: '.*.js', // Match all .js files
      name: 'Cross-Origin-Embedder-Policy',
      value: 'require-corp'
    },
    {
      match: '.*.mjs', // Match all .mjs files
      name: 'Cross-Origin-Opener-Policy',
      value: 'same-origin'
    },
    {
      match: '.*.mjs', // Match all .mjs files
      name: 'Cross-Origin-Embedder-Policy',
      value: 'require-corp'
    },
  ]
});