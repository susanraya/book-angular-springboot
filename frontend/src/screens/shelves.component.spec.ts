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

  it("[AC-012] creates a shelf and shows it in the list on success", async () => {
    vi.mocked(api.POST).mockResolvedValue({
      data: { id: "shelf-1", name: "To Read", ownerId: "user-1", createdAt: "2026-12-12T00:00:00" },
      error: undefined,
      response: { status: 200 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const nameInput: HTMLInputElement = fixture.nativeElement.querySelector("#shelf-name");
    nameInput.value = "To Read";
    nameInput.dispatchEvent(new Event("input"));
    await fixture.whenStable();

    const form = fixture.nativeElement.querySelector("form");
    form.dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.POST).toHaveBeenCalledWith("/shelves", { body: { name: "To Read" } });
    expect(fixture.nativeElement.textContent).toContain("To Read");
    expect(fixture.nativeElement.textContent).toContain("Created To Read");
  });

  it("[AC-013] shows the name-is-taken message and does not create the shelf", async () => {
    vi.mocked(api.POST).mockResolvedValue({
      data: undefined,
      error: { code: "SHELF_NAME_TAKEN", message: "You already have a shelf with this name." },
      response: { status: 409 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const nameInput: HTMLInputElement = fixture.nativeElement.querySelector("#shelf-name");
    nameInput.value = "To Read";
    nameInput.dispatchEvent(new Event("input"));
    await fixture.whenStable();

    const form = fixture.nativeElement.querySelector("form");
    form.dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.POST).toHaveBeenCalledWith("/shelves", { body: { name: "To Read" } });
    const alert = fixture.nativeElement.querySelector("#create-error");
    expect(alert?.textContent).toContain("You already have a shelf with this name.");
  });

  it("[AC-014] shows a validation message for an empty name and never calls the API", async () => {
    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const form = fixture.nativeElement.querySelector("form");
    form.dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.POST).not.toHaveBeenCalled();
    const alert = fixture.nativeElement.querySelector("#create-error");
    expect(alert?.textContent).toContain("Enter a name for the shelf.");
  });

  it("[AC-014] shows a validation message for a name over 100 characters and never calls the API", async () => {
    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const nameInput: HTMLInputElement = fixture.nativeElement.querySelector("#shelf-name");
    const longName = "a".repeat(101);
    nameInput.value = longName;
    nameInput.dispatchEvent(new Event("input"));
    await fixture.whenStable();

    const form = fixture.nativeElement.querySelector("form");
    form.dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.POST).not.toHaveBeenCalled();
    const alert = fixture.nativeElement.querySelector("#create-error");
    expect(alert?.textContent).toContain("Shelf names are 100 characters or fewer.");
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
