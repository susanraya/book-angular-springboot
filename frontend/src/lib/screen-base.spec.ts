import { Component } from "@angular/core";
import { provideRouter, Router } from "@angular/router";
import { TestBed } from "@angular/core/testing";

import { api } from "@/api/client";

import { ScreenBase } from "./screen-base";

vi.mock("@/api/client", async () => ({
  api: (await import("@/lib/api-test-double")).apiTestDouble,
}));

@Component({ selector: "app-test-protected-screen", template: `<p>protected</p>` })
class ProtectedScreen extends ScreenBase {
  readonly sessionChecked: Promise<void>;

  constructor() {
    super();
    this.sessionChecked = this.requireSession();
  }
}

describe("ScreenBase.requireSession", () => {
  beforeEach(() => {
    vi.mocked(api.GET).mockReset();
    TestBed.configureTestingModule({
      imports: [ProtectedScreen],
      providers: [provideRouter([])],
    });
  });

  it("[AC-009] leaves a screen with a valid session in place", async () => {
    vi.mocked(api.GET).mockResolvedValue({
      data: { email: "reader@example.com" },
      error: undefined,
      response: { status: 200 } as Response,
    });

    const fixture = TestBed.createComponent(ProtectedScreen);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, "navigateByUrl");

    await fixture.componentInstance.sessionChecked;
    await fixture.whenStable();

    expect(api.GET).toHaveBeenCalledWith("/me");
    expect(navigateSpy).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain("protected");
  });

  it("[AC-009] redirects to sign-in and shows no protected data once the session has ended", async () => {
    vi.mocked(api.GET).mockResolvedValue({
      data: undefined,
      error: { code: "UNAUTHORIZED", message: "The session is invalid." },
      response: { status: 401 } as Response,
    });

    const fixture = TestBed.createComponent(ProtectedScreen);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, "navigateByUrl");

    await fixture.componentInstance.sessionChecked;
    await fixture.whenStable();

    expect(navigateSpy).toHaveBeenCalled();
    expect(navigateSpy.mock.calls[0][0]).toContain("sign-in");
  });
});
