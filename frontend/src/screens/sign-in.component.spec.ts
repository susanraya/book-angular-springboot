import { provideRouter, Router } from "@angular/router";
import { TestBed } from "@angular/core/testing";

import { api } from "@/api/client";
import { clearSessionToken, getSessionToken } from "@/lib/api";

import Screen from "./sign-in.component";

vi.mock("@/api/client", async () => ({
  api: (await import("@/lib/api-test-double")).apiTestDouble,
}));

describe("Sign in screen", () => {
  beforeEach(() => {
    vi.mocked(api.POST).mockReset();
    clearSessionToken();
    TestBed.configureTestingModule({ imports: [Screen], providers: [provideRouter([])] });
  });

  function typeInto(
    fixture: ReturnType<typeof TestBed.createComponent>,
    id: string,
    value: string,
  ) {
    const input: HTMLInputElement = fixture.nativeElement.querySelector(`#${id}`);
    input.value = value;
    input.dispatchEvent(new Event("input"));
  }

  it("[AC-004] signs in and takes the user to the shelves screen", async () => {
    const email = `reader.${crypto.randomUUID()}@example.com`;
    const password = "a-correct-password";
    const token = crypto.randomUUID();
    vi.mocked(api.POST).mockResolvedValue({
      data: { token },
      error: undefined,
      response: { status: 200 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    typeInto(fixture, "signin-email", email);
    typeInto(fixture, "signin-password", password);
    await fixture.whenStable();

    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, "navigateByUrl");

    fixture.nativeElement.querySelector("form").dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.POST).toHaveBeenCalledWith("/auth/sign-in", {
      body: { email, password },
    });
    expect(fixture.nativeElement.textContent).toContain("Signed in");
    expect(getSessionToken()).toBe(token);

    await new Promise((resolve) => setTimeout(resolve, 750));
    await fixture.whenStable();

    expect(navigateSpy).toHaveBeenCalled();
    expect(navigateSpy.mock.calls[0][0]).toContain("shelves");
  });

  it("[AC-005] shows a generic incorrect-credentials message without revealing which field is wrong", async () => {
    const email = `reader.${crypto.randomUUID()}@example.com`;
    vi.mocked(api.POST).mockResolvedValue({
      data: undefined,
      error: { code: "INVALID_CREDENTIALS", message: "The email or password is incorrect." },
      response: { status: 401 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    typeInto(fixture, "signin-email", email);
    typeInto(fixture, "signin-password", "a-wrong-password");
    await fixture.whenStable();

    fixture.nativeElement.querySelector("form").dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain("Email or password is incorrect");
    expect(fixture.nativeElement.textContent).not.toContain("Signed in");
    expect(getSessionToken()).toBeNull();
  });

  it("[AC-011] masks the password input by default", async () => {
    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const input: HTMLInputElement = fixture.nativeElement.querySelector("#signin-password");
    expect(input.type).toBe("password");
  });

  it("[AC-011] never retains the plain-text password once sign-in succeeds", async () => {
    const email = `reader.${crypto.randomUUID()}@example.com`;
    const password = "a-correct-password";
    const token = crypto.randomUUID();
    vi.mocked(api.POST).mockResolvedValue({
      data: { token },
      error: undefined,
      response: { status: 200 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    typeInto(fixture, "signin-email", email);
    typeInto(fixture, "signin-password", password);
    await fixture.whenStable();

    fixture.nativeElement.querySelector("form").dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(fixture.componentInstance.password()).toBe("");
    expect(fixture.nativeElement.textContent).not.toContain(password);
  });

  it("[AC-007] offers a control to reach the self-service sign-up form", async () => {
    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const buttons: HTMLButtonElement[] = Array.from(
      fixture.nativeElement.querySelectorAll("button"),
    );
    const signUpButton = buttons.find((button) => button.textContent?.includes("Create account"));
    expect(signUpButton).toBeTruthy();

    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, "navigateByUrl");

    signUpButton!.dispatchEvent(new Event("click"));
    await fixture.whenStable();

    expect(navigateSpy).toHaveBeenCalled();
    expect(navigateSpy.mock.calls[0][0]).toContain("sign-up");
  });
});
