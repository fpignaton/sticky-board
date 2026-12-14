import { defineConfig } from '@playwright/test';
import { fileURLToPath } from 'node:url';

const GRADLEW = process.platform === 'win32' ? '.\\gradlew.bat' : './gradlew';

export default defineConfig({
  testDir: 'e2e',
  workers: 1,
  forbidOnly: Boolean(process.env.CI),
  use: {
    baseURL: 'http://localhost:7070',
    viewport: { width: 700, height: 600 },
    launchOptions: { slowMo: Number(process.env.SLOW_MO ?? 0) },
  },
  webServer: {
    command: `${GRADLEW} installDist --quiet && java -cp "build/install/sticky-board/lib/*" it.esteco.stickyboard.web.Main`,
    cwd: fileURLToPath(new URL('..', import.meta.url)),
    url: 'http://localhost:7070/api/notes',
    reuseExistingServer: !process.env.CI,
    timeout: 180_000,
  },
});
