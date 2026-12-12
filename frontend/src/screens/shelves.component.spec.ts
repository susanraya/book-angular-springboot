import { provideRouter, Router } from "@angular/router";
import { TestBed } from "@angular/core/testing";

import { api } from "@/api/client";
import { getSessionToken, setSessionToken } from "@/lib/api";

import Screen from "./shelves.component";

vi.mock("@/api/client", async () => ({
  api: (await import("@/lib/api-test-double")).apiTestDouble,
}));

function mockGet(byPath: Record<string, unknown>) {
  vi.mocked(api.GET).mockImplementation(async (path: string) => {
    if (path in byPath) return byPath[path] as never;
    throw new Error("unexpected GET " + path);
  });
}

const meOk = {
  data: { email: "reader@example.com" },
  error: undefined,
  response: { status: 200 } as Response,
};

describe("My shelves screen", () => {
  beforeEach(() => {
    vi.mocked(api.POST).mockReset();
    vi.mocked(api.GET).mockReset();
    vi.mocked(api.PATCH).mockReset();
    mockGet({
      "/me": meOk,
      "/shelves": {
        data: [],
        error: undefined,
        response: { status: 200 } as Response,
      },
    });
    setSessionToken(crypto.randomUUID());
    TestBed.configureTestingModule({ imports: [Screen], providers: [provideRouter([])] });
  });

  it("[AC-016] shows only the signed-in user's own shelves", async () => {
    mockGet({
      "/me": meOk,
      "/shelves": {
        data: [
          { id: "shelf-1", name: "To read", ownerId: "user-1", createdAt: "2026-11-28T00:00:00" },
          {
            id: "shelf-2",
            name: "Finished in 2026",
            ownerId: "user-1",
            createdAt: "2026-01-03T00:00:00",
          },
        ],
        error: undefined,
        response: { status: 200 } as Response,
      },
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    expect(api.GET).toHaveBeenCalledWith("/shelves");
    expect(fixture.nativeElement.textContent).toContain("To read");
    expect(fixture.nativeElement.textContent).toContain("Finished in 2026");
    expect(fixture.nativeElement.textContent).not.toContain("No shelves yet");
  });

  it("[AC-017] shows an empty state inviting shelf creation when the user owns no shelves", async () => {
    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    expect(api.GET).toHaveBeenCalledWith("/shelves");
    expect(fixture.nativeElement.textContent).toContain("No shelves yet");
    expect(fixture.nativeElement.textContent).toContain(
      "A shelf is a named group, like To read or Finished in 2026. Create your first one and start adding books.",
    );
  });

  it("[AC-017] shows an error state and no empty-state invitation when the shelves fail to load", async () => {
    mockGet({
      "/me": meOk,
      "/shelves": {
        data: undefined,
        error: { code: "UNAUTHORIZED", message: "The session is invalid." },
        response: { status: 401 } as Response,
      },
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain("Your shelves did not load");
    expect(fixture.nativeElement.textContent).not.toContain("No shelves yet");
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

  it("[AC-018] renames a shelf and shows the new name in the shelves list", async () => {
    mockGet({
      "/me": meOk,
      "/shelves": {
        data: [
          { id: "shelf-1", name: "To read", ownerId: "user-1", createdAt: "2026-11-28T00:00:00" },
        ],
        error: undefined,
        response: { status: 200 } as Response,
      },
    });
    vi.mocked(api.PATCH).mockResolvedValue({
      data: {
        id: "shelf-1",
        name: "Finished",
        ownerId: "user-1",
        createdAt: "2026-11-28T00:00:00",
      },
      error: undefined,
      response: { status: 200 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const buttons: HTMLButtonElement[] = Array.from(
      fixture.nativeElement.querySelectorAll("button"),
    );
    const renameButton = buttons.find((button) => button.textContent?.includes("Rename"));
    renameButton!.dispatchEvent(new Event("click"));
    await fixture.whenStable();

    const editInput: HTMLInputElement = fixture.nativeElement.querySelector("#rename-shelf-1");
    editInput.value = "Finished";
    editInput.dispatchEvent(new Event("input"));
    await fixture.whenStable();

    const renameForm = Array.from(fixture.nativeElement.querySelectorAll("form")).find((f) =>
      (f as HTMLFormElement).querySelector("#rename-shelf-1"),
    ) as HTMLFormElement;
    renameForm.dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.PATCH).toHaveBeenCalledWith("/shelves/{shelfId}", {
      params: { path: { shelfId: "shelf-1" } },
      body: { name: "Finished" },
    });
    expect(fixture.nativeElement.textContent).toContain("Finished");
    const names: string[] = Array.from(fixture.nativeElement.querySelectorAll("li")).map(
      (li) => (li as HTMLElement).textContent ?? "",
    );
    expect(names.some((text) => text.includes("To read"))).toBe(false);
  });

  it("[AC-019] shows the name-is-taken message and keeps the old name when renaming to a name already used", async () => {
    mockGet({
      "/me": meOk,
      "/shelves": {
        data: [
          { id: "shelf-1", name: "To read", ownerId: "user-1", createdAt: "2026-11-28T00:00:00" },
          {
            id: "shelf-2",
            name: "Finished",
            ownerId: "user-1",
            createdAt: "2026-01-03T00:00:00",
          },
        ],
        error: undefined,
        response: { status: 200 } as Response,
      },
    });
    vi.mocked(api.PATCH).mockResolvedValue({
      data: undefined,
      error: { code: "SHELF_NAME_TAKEN", message: "That name is taken." },
      response: { status: 409 } as Response,
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const buttons: HTMLButtonElement[] = Array.from(
      fixture.nativeElement.querySelectorAll("button"),
    );
    const renameButton = buttons.find((button) =>
      button.getAttribute("aria-label")?.includes("Rename the shelf To read"),
    );
    renameButton!.dispatchEvent(new Event("click"));
    await fixture.whenStable();

    const editInput: HTMLInputElement = fixture.nativeElement.querySelector("#rename-shelf-1");
    editInput.value = "Finished";
    editInput.dispatchEvent(new Event("input"));
    await fixture.whenStable();

    const renameForm = Array.from(fixture.nativeElement.querySelectorAll("form")).find((f) =>
      (f as HTMLFormElement).querySelector("#rename-shelf-1"),
    ) as HTMLFormElement;
    renameForm.dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.PATCH).toHaveBeenCalledWith("/shelves/{shelfId}", {
      params: { path: { shelfId: "shelf-1" } },
      body: { name: "Finished" },
    });
    const alert = fixture.nativeElement.querySelector("#rename-error-shelf-1");
    expect(alert?.textContent).toContain("That name is taken.");
    expect(fixture.nativeElement.textContent).toContain("To read");
  });

  it("[AC-020] shows a validation message for an empty new name and never calls the API", async () => {
    mockGet({
      "/me": meOk,
      "/shelves": {
        data: [
          { id: "shelf-1", name: "To read", ownerId: "user-1", createdAt: "2026-11-28T00:00:00" },
        ],
        error: undefined,
        response: { status: 200 } as Response,
      },
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const buttons: HTMLButtonElement[] = Array.from(
      fixture.nativeElement.querySelectorAll("button"),
    );
    const renameButton = buttons.find((button) => button.textContent?.includes("Rename"));
    renameButton!.dispatchEvent(new Event("click"));
    await fixture.whenStable();

    const editInput: HTMLInputElement = fixture.nativeElement.querySelector("#rename-shelf-1");
    editInput.value = "";
    editInput.dispatchEvent(new Event("input"));
    await fixture.whenStable();

    const renameForm = Array.from(fixture.nativeElement.querySelectorAll("form")).find((f) =>
      (f as HTMLFormElement).querySelector("#rename-shelf-1"),
    ) as HTMLFormElement;
    renameForm.dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.PATCH).not.toHaveBeenCalled();
    const alert = fixture.nativeElement.querySelector("#rename-error-shelf-1");
    expect(alert?.textContent).toContain("Enter a name for the shelf.");
  });

  it("[AC-020] shows a validation message for a new name over 100 characters and never calls the API", async () => {
    mockGet({
      "/me": meOk,
      "/shelves": {
        data: [
          { id: "shelf-1", name: "To read", ownerId: "user-1", createdAt: "2026-11-28T00:00:00" },
        ],
        error: undefined,
        response: { status: 200 } as Response,
      },
    });

    const fixture = TestBed.createComponent(Screen);
    await fixture.whenStable();

    const buttons: HTMLButtonElement[] = Array.from(
      fixture.nativeElement.querySelectorAll("button"),
    );
    const renameButton = buttons.find((button) => button.textContent?.includes("Rename"));
    renameButton!.dispatchEvent(new Event("click"));
    await fixture.whenStable();

    const editInput: HTMLInputElement = fixture.nativeElement.querySelector("#rename-shelf-1");
    const longName = "a".repeat(101);
    editInput.value = longName;
    editInput.dispatchEvent(new Event("input"));
    await fixture.whenStable();

    const renameForm = Array.from(fixture.nativeElement.querySelectorAll("form")).find((f) =>
      (f as HTMLFormElement).querySelector("#rename-shelf-1"),
    ) as HTMLFormElement;
    renameForm.dispatchEvent(new Event("submit"));
    await fixture.whenStable();

    expect(api.PATCH).not.toHaveBeenCalled();
    const alert = fixture.nativeElement.querySelector("#rename-error-shelf-1");
    expect(alert?.textContent).toContain("Shelf names are 100 characters or fewer.");
  });

  it("[AC-010] redirects to sign-in and shows no shelf data once the session has expired", async () => {
    mockGet({
      "/me": {
        data: undefined,
        error: { code: "UNAUTHORIZED", message: "The session is invalid." },
        response: { status: 401 } as Response,
      },
      "/shelves": {
        data: [],
        error: undefined,
        response: { status: 200 } as Response,
      },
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
