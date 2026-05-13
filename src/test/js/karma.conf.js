module.exports = function (config) {
  config.set({
    basePath: "../../..",
    frameworks: ["jasmine"],
    files: [
      "src/main/webapp/js/validation.js",
      "src/test/js/validation.spec.js",
    ],
    reporters: ["progress"],
    browsers: ["ChromeHeadless"],
    customLaunchers: {
      ChromeHeadlessCI: {
        base: "ChromeHeadless",
        flags: ["--no-sandbox", "--disable-gpu"],
      },
    },
    singleRun: true,
    autoWatch: false,
    logLevel: config.LOG_INFO,
  });
};
