// @ts-nocheck -- generated from the approved design under its plain-JavaScript contract; not hand-written TypeScript.

import { Component, signal, computed, effect } from "@angular/core";
import { FormsModule } from "@angular/forms";

import { ScreenBase } from "@/lib/screen-base";
import { UI_KIT } from "@/lib/ui";
const template = `
<style>
  .row-enter { animation: shelfIn 220ms ease-in-out; }
  .panel-enter { animation: panelIn 200ms ease-in-out; }
  @keyframes shelfIn { from { opacity: 0; transform: translateY(-4px); } to { opacity: 1; transform: none; } }
  @keyframes panelIn { from { opacity: 0; transform: translateY(-2px); } to { opacity: 1; transform: none; } }
  @media (prefers-reduced-motion: reduce) { .row-enter, .panel-enter { animation: none; } }
</style>

<div class="mx-auto w-full max-w-[1024px] px-6 pb-16 pt-6"
     [style.font-family]="brand.fontBody" [style.color]="brand.primaryColor">

  <button uiButton variant="ghost" size="sm" class="-ml-2 mb-4" (click)="navigate('shelves')">
    <ui-icon name="ArrowLeft" class="h-4 w-4" aria-hidden="true"></ui-icon>
    All shelves
  </button>

  <header class="flex flex-wrap items-end justify-between gap-4">
    <div>
      <h1 class="text-[24px] leading-tight" [style.font-family]="brand.fontHeading">{{ shelf().name }}</h1>
      <p class="mt-1 text-[14px] tabular-nums" [style.color]="brand.neutralColor">
        {{ shelf().total }} of {{ MAX }} books. {{ readCount() }} marked read. Newest first.
      </p>
    </div>
    <div class="flex items-center gap-3">
      <span class="flex items-center gap-2 text-[13px] tabular-nums" [style.color]="brand.neutralColor">
        <ui-icon name="Clock" class="h-4 w-4" aria-hidden="true"></ui-icon>
        Last synced {{ lastSynced() }}
      </span>
      <button uiButton variant="secondary" size="sm" (click)="refresh()" [disabled]="loading()">
        {{ loading() ? 'Refreshing' : 'Refresh' }}
      </button>
    </div>
  </header>

  <div class="mt-6">
    <ui-tabs [tabs]="shelfTabs()" [(value)]="activeShelf"></ui-tabs>
  </div>

  <section aria-labelledby="add-heading" class="mt-6 rounded-[6px] border p-6"
           [style.border-color]="hairline" [style.background-color]="surface">
    <h2 id="add-heading" class="text-[21px] leading-tight" [style.font-family]="brand.fontHeading">Add a book</h2>
    <p class="mt-1 text-[14px]" [style.color]="brand.neutralColor">
      Title and author are both required. The book lands at the top of {{ shelf().name }}, not read.
    </p>

    @if (isFull()) {
      <p class="panel-enter mt-4 flex items-start gap-2 rounded-[6px] border p-3 text-[14px]"
         [style.border-color]="brand.primaryColor">
        <ui-icon name="AlertCircle" class="mt-0.5 h-4 w-4 shrink-0" aria-hidden="true"></ui-icon>
        <span>Shelf is full. {{ shelf().name }} holds {{ MAX }} of {{ MAX }} books, the limit for every shelf. Delete a book to make room.</span>
      </p>
    }

    <form class="mt-4 grid gap-3 sm:grid-cols-[1fr_1fr_auto] sm:items-end" (ngSubmit)="addBook()">
      <div>
        <label uiLabel for="book-title" class="text-[13px]">Title</label>
        <input uiInput id="book-title" class="mt-1 w-full" [disabled]="isFull()"
               [(ngModel)]="title" [ngModelOptions]="{ standalone: true }"
               [attr.aria-invalid]="errors().title ? 'true' : null"
               [attr.aria-describedby]="errors().title ? 'title-error' : null" />
        @if (errors().title) {
          <p id="title-error" role="alert" class="mt-1 flex items-center gap-1 text-[13px]">
            <ui-icon name="AlertCircle" class="h-4 w-4" aria-hidden="true"></ui-icon>{{ errors().title }}
          </p>
        }
      </div>
      <div>
        <label uiLabel for="book-author" class="text-[13px]">Author</label>
        <input uiInput id="book-author" class="mt-1 w-full" [disabled]="isFull()"
               [(ngModel)]="author" [ngModelOptions]="{ standalone: true }"
               [attr.aria-invalid]="errors().author ? 'true' : null"
               [attr.aria-describedby]="errors().author ? 'author-error' : null" />
        @if (errors().author) {
          <p id="author-error" role="alert" class="mt-1 flex items-center gap-1 text-[13px]">
            <ui-icon name="AlertCircle" class="h-4 w-4" aria-hidden="true"></ui-icon>{{ errors().author }}
          </p>
        }
      </div>
      <button uiButton type="submit" class="h-11 w-full sm:w-auto" [disabled]="isFull()"
              [style.background-color]="brand.primaryColor" [style.color]="brand.backgroundColor">
        <ui-icon name="Plus" class="h-4 w-4" aria-hidden="true"></ui-icon>
        Add book
      </button>
    </form>

    @if (status()) {
      <p role="status" class="panel-enter mt-4 flex items-center gap-2 text-[14px]">
        <ui-icon name="CheckCircle" class="h-4 w-4" aria-hidden="true"></ui-icon>{{ status() }}
      </p>
    }
  </section>

  <div uiCard class="mt-10 rounded-[6px]" [style.border-color]="hairline">
    <div uiCardHeader class="flex flex-wrap items-baseline justify-between gap-2">
      <h2 uiCardTitle class="text-[18px]" [style.font-family]="brand.fontHeading">Books on this shelf</h2>
      <p uiCardDescription class="text-[13px] tabular-nums" [style.color]="brand.neutralColor">
        @if (truncated()) {
          Showing the {{ rows().length }} newest of {{ shelf().total }} books.
        } @else {
          {{ shelf().total }} {{ shelf().total === 1 ? 'book' : 'books' }}, newest added first.
        }
      </p>
    </div>

    <div uiCardContent class="px-0 pb-0">
      @if (loading()) {
        <ul class="divide-y" [style.border-color]="hairline" aria-live="polite" aria-busy="true">
          <li class="sr-only">Loading the books on this shelf.</li>
          @for (bar of skeleton; track bar) {
            <li class="flex items-center gap-4 px-6 py-4">
              <span class="h-4 w-1/3 animate-pulse rounded-[4px]" [style.background-color]="skeletonTint"></span>
              <span class="h-4 w-1/4 animate-pulse rounded-[4px]" [style.background-color]="skeletonTint"></span>
              <span class="ml-auto h-4 w-20 animate-pulse rounded-[4px]" [style.background-color]="skeletonTint"></span>
            </li>
          }
        </ul>
      } @else if (rows().length === 0) {
        <div class="px-6 py-10">
          <ui-empty title="No books on this shelf yet"
                    description="Add the first book with its title and author. It will show up here with the newest on top.">
            <button uiButton size="sm" (click)="focusTitle()"
                    [style.background-color]="brand.primaryColor" [style.color]="brand.backgroundColor">
              Add the first book
            </button>
          </ui-empty>
        </div>
      } @else {
        <div class="overflow-x-auto">
          <table uiTable class="w-full min-w-[620px] tabular-nums">
            <thead uiTHead>
              <tr uiTR>
                <th uiTH class="text-[13px]">Title</th>
                <th uiTH class="text-[13px]">Author</th>
                <th uiTH class="text-[13px]">Read status</th>
                <th uiTH class="hidden text-[13px] sm:table-cell">Added</th>
                <th uiTH class="text-right text-[13px]"><span class="sr-only">Actions</span></th>
              </tr>
            </thead>
            <tbody uiTBody>
              @for (book of rows(); track book.id) {
                @if (editingId() === book.id) {
                  <tr uiTR class="panel-enter">
                    <td uiTD colspan="5" class="p-4" [style.background-color]="surface">
                      <form class="grid gap-3 sm:grid-cols-[1fr_1fr_auto] sm:items-end"
                            (ngSubmit)="saveEdit(book)" (keydown.escape)="cancelEdit()">
                        <div>
                          <label uiLabel [attr.for]="'edit-title-' + book.id" class="text-[13px]">Title</label>
                          <input uiInput [id]="'edit-title-' + book.id" class="mt-1 w-full"
                                 [(ngModel)]="editTitle" [ngModelOptions]="{ standalone: true }" />
                        </div>
                        <div>
                          <label uiLabel [attr.for]="'edit-author-' + book.id" class="text-[13px]">Author</label>
                          <input uiInput [id]="'edit-author-' + book.id" class="mt-1 w-full"
                                 [(ngModel)]="editAuthor" [ngModelOptions]="{ standalone: true }" />
                        </div>
                        <div class="flex gap-2">
                          <button uiButton type="submit" size="sm" class="h-11"
                                  [style.background-color]="brand.primaryColor" [style.color]="brand.backgroundColor">
                            Save changes
                          </button>
                          <button uiButton type="button" variant="ghost" size="sm" class="h-11" (click)="cancelEdit()">Cancel</button>
                        </div>
                      </form>
                      @if (editError()) {
                        <p role="alert" class="mt-2 flex items-center gap-1 text-[13px]">
                          <ui-icon name="AlertCircle" class="h-4 w-4" aria-hidden="true"></ui-icon>{{ editError() }}
                        </p>
                      }
                    </td>
                  </tr>
                } @else {
                  <tr uiTR [class.row-enter]="book.isNew">
                    <td uiTD class="text-[14px] font-medium">{{ book.title }}</td>
                    <td uiTD class="text-[14px]" [style.color]="brand.neutralColor">{{ book.author }}</td>
                    <td uiTD>
                      <span uiBadge class="inline-flex items-center gap-1 rounded-full px-2 py-0.5 text-[13px]"
                            [style.background-color]="book.is_read ? brand.primaryColor : 'transparent'"
                            [style.color]="book.is_read ? brand.backgroundColor : brand.primaryColor"
                            [style.border]="book.is_read ? 'none' : '1px solid ' + hairline">
                        <ui-icon [name]="book.is_read ? 'Check' : 'Clock'" class="h-3 w-3" aria-hidden="true"></ui-icon>
                        {{ book.is_read ? 'Read' : 'Not read' }}
                      </span>
                    </td>
                    <td uiTD class="hidden text-[13px] sm:table-cell" [style.color]="brand.neutralColor">{{ book.created }}</td>
                    <td uiTD class="text-right">
                      <span class="inline-flex flex-wrap justify-end gap-2">
                        <button uiButton variant="secondary" size="sm" (click)="toggleRead(book)">
                          {{ book.is_read ? 'Mark not read' : 'Mark read' }}
                        </button>
                        <button uiButton variant="ghost" size="sm" (click)="startEdit(book)">Edit</button>
                        <button uiButton variant="ghost" size="sm" (click)="askDelete(book)">Delete</button>
                      </span>
                    </td>
                  </tr>

                  @if (confirmId() === book.id) {
                    <tr uiTR class="panel-enter">
                      <td uiTD colspan="5" class="p-4" [style.background-color]="surface">
                        <div role="alertdialog" aria-label="Confirm deleting this book"
                             class="flex flex-wrap items-center justify-between gap-3 text-[14px]"
                             (keydown.escape)="confirmId.set('')">
                          <span>Delete {{ book.title }} from {{ shelf().name }}? This is permanent, there is no undo.</span>
                          <span class="flex gap-2">
                            <button uiButton variant="ghost" size="sm" (click)="confirmId.set('')">Keep the book</button>
                            <button uiButton size="sm" (click)="deleteBook(book)"
                                    [style.background-color]="brand.primaryColor" [style.color]="brand.backgroundColor">
                              <ui-icon name="Trash" class="h-4 w-4" aria-hidden="true"></ui-icon>
                              Delete permanently
                            </button>
                          </span>
                        </div>
                      </td>
                    </tr>
                  }

                  @if (rowError() === book.id) {
                    <tr uiTR class="panel-enter">
                      <td uiTD colspan="5" class="p-4" [style.background-color]="surface">
                        <div role="alert" class="flex flex-wrap items-center justify-between gap-3 text-[14px]">
                          <span class="flex items-start gap-2">
                            <ui-icon name="AlertCircle" class="mt-0.5 h-4 w-4 shrink-0" aria-hidden="true"></ui-icon>
                            <span>We could not find {{ book.title }}. It was deleted from this shelf somewhere else, so nothing changed here.</span>
                          </span>
                          <button uiButton variant="secondary" size="sm" (click)="dropRow(book)">Clear the row</button>
                        </div>
                      </td>
                    </tr>
                  }
                }
              }
            </tbody>
          </table>
        </div>
      }
    </div>

    <div uiCardFooter class="justify-between border-t px-6 py-3 text-[13px]" [style.border-color]="hairline"
         [style.color]="brand.neutralColor">
      <span class="tabular-nums">{{ remaining() }} of {{ MAX }} places left on this shelf.</span>
      <span>Read status, edits and deletes save as you make them.</span>
    </div>
  </div>

  <hr uiSeparator class="mt-10" [style.border-color]="hairline" />
  <p class="mt-4 text-[13px]" [style.color]="brand.neutralColor">
    book-angular-springboot. Only you can see these shelves and books.
  </p>
</div>
`;

@Component({
  selector: "app-shelf-detail-screen",
  imports: [...UI_KIT, FormsModule],
  template,
})
export default class Screen extends ScreenBase {
  MAX = 50;
  skeleton = [1, 2, 3, 4];

  constructor() {
    super();
    // AC-009: a saved URL or the back button into this screen must not show book
    // data once the session has ended, even though the shared parent route stays
    // active and its own guard does not run again.
    void this.requireSession();
  }

  activeShelf = signal("s1");
  loading = signal(false);
  lastSynced = signal("09:42");
  status = signal("");
  confirmId = signal("");
  rowError = signal("");
  editingId = signal("");
  editTitle = signal("");
  editAuthor = signal("");
  editError = signal("");
  title = signal("");
  author = signal("");
  errors = signal({ title: "", author: "" });

  shelves = signal([
    { id: "s1", name: "To read", total: 7 },
    { id: "s2", name: "Reading now", total: 2 },
    { id: "s3", name: "Finished 2026", total: 50 },
    { id: "s4", name: "Borrowed from Mirjam", total: 0 },
  ]);

  books = signal({
    s1: [
      {
        id: "b1",
        title: "The Wager",
        author: "David Grann",
        is_read: false,
        created: "11 Dec 2026",
      },
      {
        id: "b2",
        title: "Orbital",
        author: "Samantha Harvey",
        is_read: false,
        created: "9 Dec 2026",
      },
      {
        id: "b3",
        title: "Tomorrow, and Tomorrow, and Tomorrow",
        author: "Gabrielle Zevin",
        is_read: false,
        created: "6 Dec 2026",
      },
      {
        id: "b4",
        title: "The Bee Sting",
        author: "Paul Murray",
        is_read: true,
        created: "2 Dec 2026",
      },
      {
        id: "b5",
        title: "The Hearing Trumpet",
        author: "Leonora Carrington",
        is_read: false,
        created: "28 Nov 2026",
        vanished: true,
      },
      {
        id: "b6",
        title: "Piranesi",
        author: "Susanna Clarke",
        is_read: false,
        created: "24 Nov 2026",
      },
      {
        id: "b7",
        title: "Klara and the Sun",
        author: "Kazuo Ishiguro",
        is_read: true,
        created: "21 Nov 2026",
      },
    ],
    s2: [
      {
        id: "b8",
        title: "Demon Copperhead",
        author: "Barbara Kingsolver",
        is_read: false,
        created: "8 Dec 2026",
      },
      {
        id: "b9",
        title: "Shrines of Gaiety",
        author: "Kate Atkinson",
        is_read: false,
        created: "1 Dec 2026",
      },
    ],
    s3: [
      { id: "b10", title: "Trust", author: "Hernan Diaz", is_read: true, created: "10 Dec 2026" },
      {
        id: "b11",
        title: "North Woods",
        author: "Daniel Mason",
        is_read: true,
        created: "4 Dec 2026",
      },
      {
        id: "b12",
        title: "Chain-Gang All-Stars",
        author: "Nana Kwame Adjei-Brenyah",
        is_read: true,
        created: "27 Nov 2026",
      },
      {
        id: "b13",
        title: "The Vaster Wilds",
        author: "Lauren Groff",
        is_read: true,
        created: "19 Nov 2026",
      },
      {
        id: "b14",
        title: "Birnam Wood",
        author: "Eleanor Catton",
        is_read: true,
        created: "12 Nov 2026",
      },
      {
        id: "b15",
        title: "Small Things Like These",
        author: "Claire Keegan",
        is_read: true,
        created: "5 Nov 2026",
      },
      {
        id: "b16",
        title: "Lessons in Chemistry",
        author: "Bonnie Garmus",
        is_read: false,
        created: "30 Oct 2026",
      },
      {
        id: "b17",
        title: "The Covenant of Water",
        author: "Abraham Verghese",
        is_read: true,
        created: "22 Oct 2026",
      },
    ],
    s4: [],
  });

  shelf = computed(
    () => this.shelves().find((s) => s.id === this.activeShelf()) || this.shelves()[0],
  );
  rows = computed(() => this.books()[this.activeShelf()] || []);
  shelfTabs = computed(() =>
    this.shelves().map((s) => ({ value: s.id, key: s.id, label: s.name })),
  );
  isFull = computed(() => this.shelf().total >= this.MAX);
  remaining = computed(() => Math.max(0, this.MAX - this.shelf().total));
  truncated = computed(() => this.shelf().total > this.rows().length);
  readCount = computed(() => this.rows().filter((b) => b.is_read).length);

  resetOnShelfChange = effect(() => {
    this.activeShelf();
    this.title.set("");
    this.author.set("");
    this.errors.set({ title: "", author: "" });
    this.status.set("");
    this.confirmId.set("");
    this.editingId.set("");
    this.rowError.set("");
  });

  get hairline() {
    return "color-mix(in srgb, " + this.brand.neutralColor + " 32%, transparent)";
  }
  get surface() {
    return (
      "color-mix(in srgb, " + this.brand.neutralColor + " 7%, " + this.brand.backgroundColor + ")"
    );
  }
  get skeletonTint() {
    return (
      "color-mix(in srgb, " + this.brand.neutralColor + " 20%, " + this.brand.backgroundColor + ")"
    );
  }

  setRows(list) {
    const map = Object.assign({}, this.books());
    map[this.activeShelf()] = list;
    this.books.set(map);
  }

  bumpTotal(delta) {
    const id = this.activeShelf();
    this.shelves.set(
      this.shelves().map((s) =>
        s.id === id ? Object.assign({}, s, { total: Math.max(0, s.total + delta) }) : s,
      ),
    );
  }

  addBook() {
    const t = this.title().trim();
    const a = this.author().trim();
    this.status.set("");
    this.errors.set({
      title: t ? "" : "Enter the title. A book needs one.",
      author: a ? "" : "Enter the author. A book needs one.",
    });
    if (!t || !a || this.isFull()) return;
    const book = {
      id: "b" + Date.now(),
      title: t,
      author: a,
      is_read: false,
      created: "Just now",
      isNew: true,
    };
    this.setRows([book].concat(this.rows()));
    this.bumpTotal(1);
    this.title.set("");
    this.author.set("");
    this.status.set("Added " + t + " by " + a + " to " + this.shelf().name + ", not read.");
  }

  toggleRead(book) {
    if (book.vanished) {
      this.rowError.set(book.id);
      return;
    }
    this.rowError.set("");
    this.setRows(
      this.rows().map((b) =>
        b.id === book.id ? Object.assign({}, b, { is_read: !b.is_read, isNew: false }) : b,
      ),
    );
    this.status.set(book.title + " is now marked " + (book.is_read ? "not read" : "read") + ".");
  }

  startEdit(book) {
    if (book.vanished) {
      this.rowError.set(book.id);
      return;
    }
    this.confirmId.set("");
    this.rowError.set("");
    this.editError.set("");
    this.editTitle.set(book.title);
    this.editAuthor.set(book.author);
    this.editingId.set(book.id);
  }

  cancelEdit() {
    this.editingId.set("");
    this.editError.set("");
  }

  saveEdit(book) {
    const t = this.editTitle().trim();
    const a = this.editAuthor().trim();
    if (!t || !a) {
      this.editError.set(
        "Both the title and the author are required. Your changes are still here.",
      );
      return;
    }
    this.setRows(
      this.rows().map((b) =>
        b.id === book.id ? Object.assign({}, b, { title: t, author: a, isNew: false }) : b,
      ),
    );
    this.editingId.set("");
    this.editError.set("");
    this.status.set("Saved " + t + " by " + a + ".");
  }

  askDelete(book) {
    if (book.vanished) {
      this.rowError.set(book.id);
      return;
    }
    this.editingId.set("");
    this.rowError.set("");
    this.confirmId.set(book.id);
  }

  deleteBook(book) {
    this.setRows(this.rows().filter((b) => b.id !== book.id));
    this.bumpTotal(-1);
    this.confirmId.set("");
    this.status.set("Deleted " + book.title + " from " + this.shelf().name + ".");
  }

  dropRow(book) {
    this.setRows(this.rows().filter((b) => b.id !== book.id));
    this.bumpTotal(-1);
    this.rowError.set("");
    this.status.set("Removed " + book.title + " from the list. It was already gone.");
  }

  refresh() {
    if (this.loading()) return;
    this.loading.set(true);
    setTimeout(() => {
      this.loading.set(false);
      this.lastSynced.set("just now");
    }, 700);
  }

  focusTitle() {
    const el = document.getElementById("book-title");
    if (el) el.focus();
  }
}
