import "dotenv/config";
import { defineConfig, env } from "prisma/config";

export default defineConfig({
  // Resolved relative to this config file (database/prisma/)
  schema: ".",
  migrations: {
    path: "migrations",
  },
  datasource: {
    url: env("DATABASE_URL"),
  },
});
