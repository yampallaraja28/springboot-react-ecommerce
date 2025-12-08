const path = require('path');

module.exports = {
  webpack: {
    configure: (webpackConfig) => {
      // Find the rule that handles TypeScript files
      const tsRule = webpackConfig.module.rules.find(
        (rule) => rule.oneOf
      );

      if (tsRule && tsRule.oneOf) {
        // Find babel-loader rule
        const babelLoaderRule = tsRule.oneOf.find(
          (rule) => rule.test && rule.test.toString().includes('tsx')
        );

        if (babelLoaderRule) {
          // Extend include to cover packages directory
          babelLoaderRule.include = [
            babelLoaderRule.include,
            path.resolve(__dirname, 'packages'),
          ];
        }
      }

      // Disable source-map-loader for packages directory
      webpackConfig.module.rules = webpackConfig.module.rules.map((rule) => {
        if (rule.enforce === 'pre') {
          if (!rule.exclude) {
            rule.exclude = [];
          }
          if (Array.isArray(rule.exclude)) {
            rule.exclude.push(path.resolve(__dirname, 'packages'));
          } else {
            rule.exclude = [rule.exclude, path.resolve(__dirname, 'packages')];
          }
        }
        return rule;
      });

      return webpackConfig;
    },
  },
};
