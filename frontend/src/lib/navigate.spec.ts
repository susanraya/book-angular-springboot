import { SIGN_IN_ROUTE, toPath } from "./navigate";

describe("navigate", () => {
  it("[AC-010] resolves the sign-in route slug to the path the guard redirects to", () => {
    expect(toPath(SIGN_IN_ROUTE)).toBe("/sign-in");
  });

  it("[AC-010] normalizes a route slug the same way regardless of leading or trailing slashes", () => {
    expect(toPath("/sign-in/")).toBe("/sign-in");
    expect(toPath("sign-in")).toBe("/sign-in");
  });

  it("[AC-010] always lands on a real path, never an empty one, so a redirect never goes nowhere", () => {
    expect(toPath("")).toBe("/");
    expect(toPath("   ")).toBe("/");
  });

  it("[AC-010] lower-cases and hyphenates a route slug consistently", () => {
    expect(toPath("Shelf Detail")).toBe("/shelf-detail");
  });
});
