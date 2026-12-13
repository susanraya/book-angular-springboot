import { vi } from "vitest";

/**
 * The one mock object every spec file's `vi.mock("@/api/client", ...)` returns.
 *
 * Vitest's module registry is shared across the spec files that run in the same worker,
 * and a production file that imports `api` (such as `screen-base.ts`) is evaluated once
 * and keeps whichever mock was bound first -- not necessarily the one belonging to the
 * spec file whose test is currently running. Every spec file mocking this module returns
 * *this* same object instead of a fresh one, so whichever file's `vi.mock` call wins the
 * race, every file's `vi.mocked(api.GET)` / `vi.mocked(api.POST)` calls still configure
 * the spies the production code actually calls.
 */
export const apiTestDouble = {
  GET: vi.fn(),
  POST: vi.fn(),
  PATCH: vi.fn(),
  DELETE: vi.fn(),
  PUT: vi.fn(),
};
