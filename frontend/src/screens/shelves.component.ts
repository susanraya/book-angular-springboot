// @ts-nocheck -- generated from the approved design under its plain-JavaScript contract; not hand-written TypeScript.
/* eslint-disable @typescript-eslint/no-unused-vars */
import { Component, signal, computed } from "@angular/core";
import { FormsModule } from "@angular/forms";

import { api } from "@/api/client";
import { clearSessionToken } from "@/lib/api";
import { ScreenBase } from "@/lib/screen-base";
import { UI_KIT } from "@/lib/ui";
const template = `
<style>
  @keyframes rowEnter { from { opacity: 0; transform: translateY(-6px); } to { opacity: 1; transform: none; } }
  .row-enter { animation: rowEnter 220ms ease-in-out; }
  @keyframes panelOpen { from { opacity: 0; transform: translateY(-4px); } to { opacity: 1; transform: none; } }
  .panel-open { animation: panelOpen 200ms ease-in-out; }
  @media (prefers-reduced-motion: reduce) {
    .row-enter, .panel-open { animation: none; }
  }
</style>

<div class="mx-auto w-full max-w-[1024px] px-6 py-10"
     [style.background-color]="brand.backgroundColor"
     [style.color]="brand.primaryColor"
     [style.font-family]="brand.fontBody">

  <header class="flex flex-wrap items-start justify-between gap-6">
    <div class="min-w-0">
      <h1 class="text-[24px] leading-tight" [style.font-family]="brand.fontHeading">My shelves</h1>
      <p class="mt-2 text-[14px] leading-6" [style.color]="brand.neutralColor" style="font-variant-numeric: tabular-nums;">
        {{ countLabel() }} on this account, {{ totalBooks() }} books in all. Signed in as {{ email }}.
      </p>
    </div>
    <button uiButton variant="secondary" size="sm" class="min-h-[44px]" (click)="signOut()">
      <ui-icon name="ArrowLeft" class="h-4 w-4 mr-2" aria-hidden="true"></ui-icon>
      Sign out
    </button>
  </header>

  <hr uiSeparator class="my-6" [style.border-color]="hairline" />

  <!-- Focal point: create a shelf -->
  <section aria-labelledby="create-heading" class="p-6" style="border-width:1px;border-style:solid;border-radius:6px"
           [style.border-color]="hairline">
    <h2 id="create-heading" class="text-[21px] leading-tight" [style.font-family]="brand.fontHeading">Create a shelf</h2>
    <p class="mt-1 text-[14px] leading-6" [style.color]="brand.neutralColor">
      Up to 100 characters, and different from your other shelf names. Each shelf holds up to {{ maxBooks }} books.
    </p>

    <form class="mt-4" (ngSubmit)="createShelf()" novalidate>
      <div class="flex items-end justify-between gap-4">
        <label uiLabel for="shelf-name" class="text-[13px]">Shelf name</label>
        <span class="text-[13px]" style="font-variant-numeric: tabular-nums;"
              [style.color]="newName().length > 100 ? brand.primaryColor : brand.neutralColor"
              [style.font-weight]="newName().length > 100 ? '600' : '400'">
          {{ newName().length }}/100
        </span>
      </div>
      <div class="mt-2 flex flex-col gap-2 sm:flex-row">
        <input uiInput id="shelf-name" name="shelfName" class="min-h-[44px] flex-1" maxlength="120"
               [(ngModel)]="newName"
               [attr.aria-invalid]="formError() ? 'true' : null"
               [attr.aria-describedby]="formError() ? 'create-error' : null" />
        <button uiButton type="submit" size="sm" class="min-h-[44px] sm:w-44" [disabled]="creating()">
          <ui-icon name="Plus" class="h-4 w-4 mr-2" aria-hidden="true"></ui-icon>
          {{ creating() ? 'Creating…' : 'Create shelf' }}
        </button>
      </div>
      @if (formError()) {
        <p id="create-error" role="alert" class="panel-open mt-3 flex items-start gap-2 text-[14px] leading-6">
          <ui-icon name="AlertCircle" class="h-4 w-4 mt-1 shrink-0" aria-hidden="true"></ui-icon>
          <span>{{ formError() }}</span>
        </p>
      }
    </form>
  </section>

  @if (notice()) {
    <p role="status" class="panel-open mt-4 flex items-start gap-2 p-4 text-[14px] leading-6"
       style="border-width:1px;border-style:solid;border-radius:6px" [style.border-color]="hairline">
      <ui-icon name="CheckCircle" class="h-4 w-4 mt-1 shrink-0" aria-hidden="true"></ui-icon>
      <span class="flex-1">{{ notice() }}</span>
      <button uiButton variant="ghost" size="sm" aria-label="Dismiss this message" (click)="notice.set(null)">
        <ui-icon name="X" class="h-4 w-4" aria-hidden="true"></ui-icon>
      </button>
    </p>
  }

  <!-- List toolbar -->
  <section aria-labelledby="list-heading" class="mt-10">
    <div class="flex flex-wrap items-end justify-between gap-4">
      <div>
        <h2 id="list-heading" class="text-[21px] leading-tight" [style.font-family]="brand.fontHeading">Your shelves</h2>
        <p class="mt-1 text-[13px]" [style.color]="brand.neutralColor" style="font-variant-numeric: tabular-nums;">
          @if (stale()) {
            Saved on this device at {{ lastSynced() }}. Refresh to check for changes.
          } @else {
            Showing {{ filtered().length }} of {{ shelves().length }}. Synced at {{ lastSynced() }}.
          }
        </p>
      </div>
      <div class="flex flex-wrap items-end gap-3">
        <div>
          <label uiLabel for="shelf-filter" class="text-[13px]">Find a shelf</label>
          <input uiInput id="shelf-filter" name="shelfFilter" class="mt-2 min-h-[44px] w-56" [(ngModel)]="query" />
        </div>
        <button uiButton variant="ghost" size="sm" class="min-h-[44px]" (click)="refresh()" [disabled]="status() === 'loading'">
          <ui-icon name="Clock" class="h-4 w-4 mr-2" aria-hidden="true"></ui-icon>
          {{ status() === 'loading' ? 'Refreshing' : 'Refresh' }}
        </button>
      </div>
    </div>

    @switch (status()) {
      @case ('loading') {
        <ul class="mt-6" role="list" aria-label="Loading your shelves">
          @for (n of skeletons; track n) {
            <li class="py-6" style="border-top-width:1px;border-top-style:solid" [style.border-color]="hairline">
              <div class="h-4 w-48 animate-pulse" [style.background-color]="hairline" style="border-radius:4px"></div>
              <div class="mt-3 h-[2px] w-40 animate-pulse" [style.background-color]="hairline"></div>
              <div class="mt-3 h-3 w-64 animate-pulse" [style.background-color]="hairlineSoft" style="border-radius:4px"></div>
            </li>
          }
        </ul>
      }
      @case ('error') {
        <div class="mt-6 p-6" style="border-width:1px;border-style:solid;border-radius:6px" [style.border-color]="hairline">
          <h3 class="text-[18px]" [style.font-family]="brand.fontHeading">Your shelves did not load</h3>
          <p class="mt-2 text-[14px] leading-6" [style.color]="brand.neutralColor">
            The browser is offline, so we could not reach your account. Your shelves are safe. Reconnect and try again.
          </p>
          <button uiButton size="sm" class="mt-4 min-h-[44px]" (click)="refresh()">Try again</button>
        </div>
      }
      @default {
        @if (shelves().length === 0) {
          <div class="mt-6">
            <ui-empty title="No shelves yet"
                      description="A shelf is a named group, like To read or Finished in 2026. Create your first one and start adding books.">
              <button uiButton size="sm" class="min-h-[44px]" (click)="focusCreate()">Name your first shelf</button>
            </ui-empty>
          </div>
        } @else if (filtered().length === 0) {
          <div class="mt-6">
            <ui-empty title="No shelf matches that"
                      [description]="'Nothing here is called ' + query() + '. Try a shorter word, or clear the filter to see all ' + shelves().length + ' shelves.'">
              <button uiButton variant="secondary" size="sm" class="min-h-[44px]" (click)="query.set('')">Clear the filter</button>
            </ui-empty>
          </div>
        } @else {
          <ul class="mt-4" role="list">
            @for (s of filtered(); track s.id) {
              <li class="py-6" [class.row-enter]="s.fresh"
                  style="border-top-width:1px;border-top-style:solid" [style.border-color]="hairline"
                  (keydown.escape)="dismissRow()">

                @if (editingId() === s.id) {
                  <form class="panel-open" (ngSubmit)="saveRename(s)" novalidate>
                    <label uiLabel [attr.for]="'rename-' + s.id" class="text-[13px]">Rename {{ s.name }}</label>
                    <div class="mt-2 flex flex-col gap-2 sm:flex-row">
                      <input uiInput [id]="'rename-' + s.id" name="editName" class="min-h-[44px] flex-1" maxlength="120"
                             [(ngModel)]="editName"
                             [attr.aria-invalid]="editError() ? 'true' : null"
                             [attr.aria-describedby]="editError() ? 'rename-error-' + s.id : null" />
                      <button uiButton type="submit" size="sm" class="min-h-[44px]">Save name</button>
                      <button uiButton type="button" variant="ghost" size="sm" class="min-h-[44px]" (click)="cancelRename()">Cancel</button>
                    </div>
                    @if (editError()) {
                      <p [id]="'rename-error-' + s.id" role="alert" class="mt-3 flex items-start gap-2 text-[14px] leading-6">
                        <ui-icon name="AlertCircle" class="h-4 w-4 mt-1 shrink-0" aria-hidden="true"></ui-icon>
                        <span>{{ editError() }}</span>
                      </p>
                    }
                  </form>
                } @else {
                  <div class="flex flex-wrap items-start justify-between gap-4">
                    <div class="min-w-0">
                      <button class="text-left transition-opacity duration-200 ease-in-out hover:opacity-70 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4"
                              [style.outline-color]="brand.primaryColor" (click)="openShelf(s)">
                        <span class="text-[21px] leading-tight" [style.font-family]="brand.fontHeading">{{ s.name }}</span>
                      </button>
                      <!-- capacity rule: the shelf edge, filled to its book count -->
                      <div class="mt-2 h-[2px] w-40" aria-hidden="true" [style.background-color]="hairlineSoft">
                        <div class="h-full transition-[width] duration-300 ease-in-out"
                             [style.width]="pct(s.books)" [style.background-color]="brand.primaryColor"></div>
                      </div>
                      <p class="mt-2 flex flex-wrap items-center gap-x-6 gap-y-1 text-[13px]"
                         [style.color]="brand.neutralColor" style="font-variant-numeric: tabular-nums;">
                        <span>{{ s.books === 0 ? 'No books yet' : s.books + ' of ' + maxBooks + ' books' }}</span>
                        <span>Added {{ s.added }}</span>
                      </p>
                    </div>

                    <div class="flex flex-wrap items-center gap-2">
                      @if (s.books >= maxBooks) {
                        <span uiBadge variant="secondary">Full</span>
                      }
                      <button uiButton variant="ghost" size="sm" class="min-h-[44px]"
                              [attr.aria-label]="'Rename the shelf ' + s.name" (click)="startRename(s)">
                        <ui-icon name="Edit" class="h-4 w-4 mr-2" aria-hidden="true"></ui-icon>
                        Rename
                      </button>
                      <button uiButton variant="ghost" size="sm" class="min-h-[44px]"
                              [attr.aria-label]="'Delete the shelf ' + s.name" (click)="askDelete(s.id)">
                        <ui-icon name="Trash" class="h-4 w-4 mr-2" aria-hidden="true"></ui-icon>
                        Delete
                      </button>
                      <button uiButton variant="secondary" size="sm" class="min-h-[44px]"
                              [attr.aria-label]="'Open the shelf ' + s.name" (click)="openShelf(s)">
                        Open
                        <ui-icon name="ChevronRight" class="h-4 w-4 ml-2" aria-hidden="true"></ui-icon>
                      </button>
                    </div>
                  </div>

                  @if (confirmingId() === s.id) {
                    <div class="panel-open mt-4 p-4" role="group" [attr.aria-label]="'Confirm deleting ' + s.name"
                         style="border-width:1px;border-style:solid;border-radius:6px" [style.border-color]="brand.primaryColor">
                      <p class="text-[14px] leading-6">
                        Delete {{ s.name }}{{ s.books > 0 ? ' and the ' + s.books + ' books on it' : '' }}? This is permanent. There is no trash and no undo.
                      </p>
                      <div class="mt-3 flex flex-wrap gap-2">
                        <button uiButton size="sm" class="min-h-[44px]" (click)="confirmDelete(s)">Delete permanently</button>
                        <button uiButton variant="ghost" size="sm" class="min-h-[44px]" (click)="cancelDelete()">Keep shelf</button>
                      </div>
                    </div>
                  }
                }
              </li>
            }
          </ul>
        }
      }
    }
  </section>

  <hr uiSeparator class="mt-10" [style.border-color]="hairline" />
  <footer class="flex flex-wrap items-center justify-between gap-4 pt-6 pb-2 text-[13px]" [style.color]="brand.neutralColor">
    <p>book-angular-springboot. Shelves and books are visible only to the account that created them.</p>
    <p style="font-variant-numeric: tabular-nums;">Per-shelf limit: {{ maxBooks }} books</p>
  </footer>
</div>
`;

@Component({
  selector: "app-shelves-screen",
  imports: [...UI_KIT, FormsModule],
  template,
})
export default class Screen extends ScreenBase {
  constructor() {
    super();
    // AC-010: a saved URL or the back button into this screen must not show shelf or
    // book data once the session has expired or ended, even though the shared parent
    // route stays active and its own guard does not run again.
    void this.requireSession();
    // AC-016, AC-017: load only the signed-in user's own shelves, whether that is
    // several, one or none.
    void this.loadShelves();
  }

  email = "susan.raya@quorq.ai";
  maxBooks = 50;
  today = "12 Dec 2026";
  skeletons = [1, 2, 3, 4];

  status = signal("loading");
  stale = signal(false);
  lastSynced = signal("");
  query = signal("");
  newName = signal("");
  formError = signal("");
  creating = signal(false);
  notice = signal(null);
  editingId = signal(null);
  editName = signal("");
  editError = signal("");
  confirmingId = signal(null);
  nextId = signal(109);

  // AC-016, AC-017: the signed-in user's own shelves, fetched from the server; an
  // empty list is a real state (no shelves yet), not a loading placeholder.
  shelves = signal([]);

  filtered = computed(() => {
    const q = this.query().trim().toLowerCase();
    if (!q) return this.shelves();
    return this.shelves().filter((s) => s.name.toLowerCase().includes(q));
  });

  totalBooks = computed(() => this.shelves().reduce((sum, s) => sum + s.books, 0));

  countLabel = computed(() => {
    const n = this.shelves().length;
    return n === 1 ? "1 shelf" : n + " shelves";
  });

  get hairline() {
    return "color-mix(in srgb, " + this.brand.neutralColor + " 38%, transparent)";
  }

  get hairlineSoft() {
    return "color-mix(in srgb, " + this.brand.neutralColor + " 20%, transparent)";
  }

  pct(books) {
    const v = Math.max(0, Math.min(100, Math.round((books / this.maxBooks) * 100)));
    return v + "%";
  }

  formatDate(iso) {
    if (!iso) return "";
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) return "";
    return d.toLocaleDateString("en-GB", { day: "numeric", month: "short", year: "numeric" });
  }

  formatTime(d) {
    return d.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit", hour12: false });
  }

  async loadShelves() {
    // AC-016: the server scopes this list to the signed-in user, so whatever it
    // returns is shown as-is -- never any shelf belonging to another user.
    this.status.set("loading");
    const { data, error } = await api.GET("/shelves");
    if (error) {
      this.status.set("error");
      return;
    }
    const list = (Array.isArray(data) ? data : []) as Array<{
      id: string;
      name: string;
      createdAt?: string;
    }>;
    // AC-017: an empty list here renders the empty state, not an error.
    this.shelves.set(
      list.map((s) => ({
        id: s.id,
        name: s.name,
        books: 0,
        added: this.formatDate(s.createdAt),
        fresh: false,
      })),
    );
    this.status.set("ready");
    this.stale.set(false);
    this.lastSynced.set(this.formatTime(new Date()));
  }

  async createShelf() {
    const name = this.newName().trim();
    // AC-014: an empty name or one over 100 characters never reaches the server.
    if (!name) {
      this.formError.set("Enter a name for the shelf.");
      return;
    }
    if (name.length > 100) {
      this.formError.set(
        "Shelf names are 100 characters or fewer. This one is " + name.length + ".",
      );
      return;
    }

    this.creating.set(true);
    this.formError.set("");
    const { data, error } = await api.POST("/shelves", { body: { name } });
    this.creating.set(false);

    if (error) {
      // AC-013: the server enforces per-user name uniqueness; surface its message,
      // which names the clash ("You already have a shelf with this name.").
      this.formError.set(error.message || "That name is taken.");
      return;
    }

    // AC-012: the created shelf, owned by the signed-in user, appears in the list.
    const shelf = { id: data.id, name: data.name, books: 0, added: this.today, fresh: true };
    this.shelves.set([shelf, ...this.shelves()]);
    this.newName.set("");
    this.formError.set("");
    this.query.set("");
    this.notice.set("Created " + name + ". Open it to add the first book.");
  }

  focusCreate() {
    const el = document.getElementById("shelf-name");
    if (el) el.focus();
  }

  startRename(shelf) {
    this.confirmingId.set(null);
    this.editError.set("");
    this.editName.set(shelf.name);
    this.editingId.set(shelf.id);
  }

  renaming = signal(false);

  async saveRename(shelf) {
    const name = this.editName().trim();
    // AC-020: an empty name or one over 100 characters never reaches the server.
    if (!name) {
      this.editError.set("Enter a name for the shelf.");
      return;
    }
    if (name.length > 100) {
      this.editError.set(
        "Shelf names are 100 characters or fewer. This one is " + name.length + ".",
      );
      return;
    }

    const was = shelf.name;
    this.renaming.set(true);
    this.editError.set("");
    const { data, error } = await api.PATCH("/shelves/{shelfId}", {
      params: { path: { shelfId: shelf.id } },
      body: { name },
    });
    this.renaming.set(false);

    if (error) {
      // AC-019: the server enforces per-user name uniqueness; surface its message.
      this.editError.set(error.message || "That name is taken.");
      return;
    }

    // AC-018: the renamed shelf's new name is shown in the shelves list.
    const newName = data?.name ?? name;
    this.shelves.set(this.shelves().map((s) => (s.id === shelf.id ? { ...s, name: newName } : s)));
    this.editingId.set(null);
    this.editError.set("");
    this.notice.set(
      was === newName ? "Name kept as " + newName + "." : "Renamed " + was + " to " + newName + ".",
    );
  }

  cancelRename() {
    this.editingId.set(null);
    this.editError.set("");
  }

  askDelete(id) {
    this.editingId.set(null);
    this.confirmingId.set(id);
  }

  cancelDelete() {
    this.confirmingId.set(null);
  }

  dismissRow() {
    this.cancelDelete();
    this.cancelRename();
  }

  confirmDelete(shelf) {
    this.shelves.set(this.shelves().filter((s) => s.id !== shelf.id));
    this.confirmingId.set(null);
    this.notice.set(
      shelf.books > 0
        ? "Deleted " + shelf.name + " and its " + shelf.books + " books."
        : "Deleted " + shelf.name + ".",
    );
  }

  openShelf(shelf) {
    this.navigate("shelf-detail");
  }

  async signOut() {
    // AC-008: end the session on the server, clear it locally so no later call is sent
    // with it, then return to sign-in regardless of whether the server call succeeded --
    // the user asked to leave this account, so a network error must not strand them here.
    try {
      await api.POST("/auth/sign-out");
    } finally {
      clearSessionToken();
      this.navigate("sign-in");
    }
  }

  refresh() {
    void this.loadShelves();
  }
}
