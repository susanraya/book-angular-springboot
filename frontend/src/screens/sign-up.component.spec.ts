import { provideRouter } from "@angular/router";
import { TestBed } from "@angular/core/testing";

import { api } from "@/api/client";

import Screen from "./sign-up.component";

vi.mock("@/api/client", async () => ({
  api: (await import("@/lib/api-test-double")).apiTestDouble,
}));

describe("Sign up screen", () => {
  beforeEach(() => {
    vi.mocked(api.POST).mockReset();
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

  it("[AC-001] creates the account and directs the user to sign in", async () => {
    const email = `reader.${crypto.randomUUID()}@example.com`;
    vi.mocked(api.POST).mockResolvedValue({
      data: { id: "1", email, createdAt: "2026-01-01T00:00:00" },
      error: undefined,
      response: { status: 200 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    typeInto(fixture, "email", email);
    typeInto(fixture, "password", "a-strong-password");
    await fixture.whenStable();

    fixture.nativeElement.querySelector("form").dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.POST).toHaveBeenCalledWith("/auth/sign-up", {
      body: { email, password: "a-strong-password" },
    });
    expect(fixture.nativeElement.textContent).toContain("Account created");
    expect(fixture.nativeElement.textContent).toContain(email);
    expect(fixture.nativeElement.textContent).toContain("Go to sign in");
  });

  it("[AC-011] masks the password input by default", async () => {
    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const input: HTMLInputElement = fixture.nativeElement.querySelector("#password");
    expect(input.type).toBe("password");
  });

  it("[AC-011] never retains or displays the plain-text password once the account is created", async () => {
    const email = `reader.${crypto.randomUUID()}@example.com`;
    const password = "a-strong-password";
    vi.mocked(api.POST).mockResolvedValue({
      data: { id: "1", email, createdAt: "2026-01-01T00:00:00" },
      error: undefined,
      response: { status: 200 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    typeInto(fixture, "email", email);
    typeInto(fixture, "password", password);
    await fixture.whenStable();

    fixture.nativeElement.querySelector("form").dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(fixture.componentInstance.password()).toBe("");
    expect(fixture.nativeElement.textContent).not.toContain(password);
  });

  it("[AC-002] shows the already-in-use message for a duplicate email", async () => {
    const email = `reader.${crypto.randomUUID()}@example.com`;
    vi.mocked(api.POST).mockResolvedValue({
      data: undefined,
      error: {
        code: "EMAIL_ALREADY_IN_USE",
        message: "An account already exists for this email address.",
      },
      response: { status: 409 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    typeInto(fixture, "email", email);
    typeInto(fixture, "password", "a-strong-password");
    await fixture.whenStable();

    fixture.nativeElement.querySelector("form").dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain(
      "An account already exists for this email address.",
    );
    expect(fixture.nativeElement.textContent).toContain("Sign in with this address instead");
    expect(fixture.nativeElement.textContent).not.toContain("Account created");
  });

  it("[AC-003] shows a validation message when the email field is left blank", async () => {
    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    typeInto(fixture, "password", "a-strong-password");
    await fixture.whenStable();

    fixture.nativeElement.querySelector("form").dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.POST).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain(
      "Enter the email address you want to sign in with.",
    );
  });

  it("[AC-003] shows a validation message when the password field is left blank", async () => {
    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    typeInto(fixture, "email", `reader.${crypto.randomUUID()}@example.com`);
    await fixture.whenStable();

    fixture.nativeElement.querySelector("form").dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.POST).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain(
      "Choose a password. Nothing else is needed to sign up.",
    );
  });
});
