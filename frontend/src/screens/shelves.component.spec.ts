import { provideRouter, Router } from "@angular/router";
import { TestBed } from "@angular/core/testing";

import { api } from "@/api/client";
import { getSessionToken, setSessionToken } from "@/lib/api";

import Screen from "./shelves.component";

vi.mock("@/api/client", async () => ({
  api: (await import("@/lib/api-test-double")).apiTestDouble,
}));

describe("My shelves screen", () => {
  beforeEach(() => {
    vi.mocked(api.POST).mockReset();
    vi.mocked(api.GET).mockReset();
    vi.mocked(api.GET).mockResolvedValue({
      data: { email: "reader@example.com" },
      error: undefined,
      response: { status: 200 } as Response,
    });
    setSessionToken(crypto.randomUUID());
    TestBed.configureTestingModule({ imports: [Screen], providers: [provideRouter([])] });
  });

  it("[AC-008] signs out, clears the session and returns to sign-in", async () => {
    vi.mocked(api.POST).mockResolvedValue({
      data: {},
      error: undefined,
      response: { status: 200 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, "navigateByUrl");

    const buttons: HTMLButtonElement[] = Array.from(
      fixture.nativeElement.querySelectorAll("button"),
    );
    const signOutButton = buttons.find((button) => button.textContent?.includes("Sign out"));
    expect(signOutButton).toBeTruthy();
    signOutButton!.dispatchEvent(new Event("click"));
    await fixture.whenStable();

    expect(api.POST).toHaveBeenCalledWith("/auth/sign-out");
    expect(getSessionToken()).toBeNull();
    expect(navigateSpy).toHaveBeenCalled();
    expect(navigateSpy.mock.calls[0][0]).toContain("sign-in");
  });

  it("[AC-008] still clears the session and returns to sign-in when the server call fails", async () => {
    vi.mocked(api.POST).mockResolvedValue({
      data: undefined,
      error: { code: "UNAUTHORIZED", message: "The session is invalid." },
      response: { status: 401 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, "navigateByUrl");

    const buttons: HTMLButtonElement[] = Array.from(
      fixture.nativeElement.querySelectorAll("button"),
    );
    const signOutButton = buttons.find((button) => button.textContent?.includes("Sign out"));
    signOutButton!.dispatchEvent(new Event("click"));
    await fixture.whenStable();

    expect(getSessionToken()).toBeNull();
    expect(navigateSpy).toHaveBeenCalled();
    expect(navigateSpy.mock.calls[0][0]).toContain("sign-in");
  });

  it("[AC-010] redirects to sign-in and shows no shelf data once the session has expired", async () => {
    vi.mocked(api.GET).mockResolvedValue({
      data: undefined,
      error: { code: "UNAUTHORIZED", message: "The session is invalid." },
      response: { status: 401 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, "navigateByUrl");

    await fixture.whenStable();

    expect(api.GET).toHaveBeenCalledWith("/me");
    expect(navigateSpy).toHaveBeenCalled();
    expect(navigateSpy.mock.calls[0][0]).toContain("sign-in");
  });
});
