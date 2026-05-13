/**
 * Copies compiled nhsuk-frontend assets from node_modules into the webapp
 * so the WAR is self-contained (no CDN dependency at runtime).
 */
const fs = require("fs");
const path = require("path");

const root = path.join(__dirname, "..");
const src = path.join(root, "node_modules", "nhsuk-frontend", "dist");
const dest = path.join(root, "src", "main", "webapp", "nhsuk");

function copyDir(from, to) {
  fs.mkdirSync(to, { recursive: true });
  for (const entry of fs.readdirSync(from)) {
    const srcPath = path.join(from, entry);
    const destPath = path.join(to, entry);
    if (fs.statSync(srcPath).isDirectory()) {
      copyDir(srcPath, destPath);
    } else {
      fs.copyFileSync(srcPath, destPath);
    }
  }
}

if (!fs.existsSync(src)) {
  console.error(`nhsuk-frontend dist not found at ${src}. Run 'npm install' first.`);
  process.exit(1);
}

copyDir(src, dest);
console.log(`NHS frontend assets copied to ${dest}`);
