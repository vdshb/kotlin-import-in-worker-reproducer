config.resolve = {
    fallback: {
        fs: false,
        path: false,
        crypto: false
    }
}

var CopyWebpackPlugin = require('copy-webpack-plugin');
config.plugins.push(
    new CopyWebpackPlugin(
        {
            patterns: [
                  "../../../node_modules/@sqlite.org/**/*",
            ]
        }
    )
);
