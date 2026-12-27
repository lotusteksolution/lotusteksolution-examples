import { createApp } from "./app";
import { loadConfig } from "./config";

const config = loadConfig(process.env);
const app = createApp(config);

app.listen(config.port, () => {
  // performance.now() counts from process start, so this is your startup time.
  const ms = performance.now().toFixed(1);
  console.log(`listening on :${config.port} after ${ms} ms`);
});
