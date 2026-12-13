import { TestBed } from "@angular/core/testing";
import { Router, provideRouter } from "@angular/router";

import { api } from "@/api/client";

import { AppComponent, routes } from "./app.component";

vi.mock("@/api/client", async () => ({
  api: (await import("@/lib/api-test-double")).apiTestDouble,
}));

describe("App", () => {
  beforeEach(() => {
    vi.mocked(api.GET).mockReset();
  });

  it("renders a screen inside the app shell and shows its menu", async () => {
    vi.mocked(api.GET).mockResolvedValue({
      data: { id: crypto.randomUUID(), email: "reader@example.com" },
      error: undefined,
      response: { status: 200 } as Response,
    });

    TestBed.configureTestingModule({ imports: [AppComponent], providers: [provideRouter(routes)] });
    const fixture = TestBed.createComponent(AppComponent);
    await TestBed.inject(Router).navigateByUrl("/shelves");
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain("My shelves");
  });

  it("[AC-006] redirects a signed-out visitor requesting a protected URL to sign-in, showing no shelf or book data", async () => {
    vi.mocked(api.GET).mockResolvedValue({
      data: undefined,
      error: { code: "UNAUTHENTICATED", message: "Sign in to continue." },
      response: { status: 401 } as Response,
    });

    TestBed.configureTestingModule({ imports: [AppComponent], providers: [provideRouter(routes)] });
    const fixture = TestBed.createComponent(AppComponent);
    const router = TestBed.inject(Router);
    await router.navigateByUrl("/shelves");
    await fixture.whenStable();

    expect(router.url).toBe("/sign-in");
    expect(fixture.nativeElement.textContent).not.toContain("My shelves");
  });
});
