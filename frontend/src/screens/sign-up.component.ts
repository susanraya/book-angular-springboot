// @ts-nocheck -- generated from the approved design under its plain-JavaScript contract; not hand-written TypeScript.
/* eslint-disable @typescript-eslint/no-unused-vars */
import { Component, signal, computed } from "@angular/core";
import { FormsModule } from "@angular/forms";

import { ScreenBase } from "@/lib/screen-base";
import { UI_KIT } from "@/lib/ui";
const template = `
<div class="min-h-screen w-full"
     [style.background-color]="brand.backgroundColor"
     [style.color]="brand.primaryColor"
     [style.font-family]="brand.fontBody"
     [style.--ring]="brand.primaryColor">

  <style>
    @keyframes bsRise { from { opacity: 0; transform: translateY(8px); } to { opacity: 1; transform: none; } }
    @keyframes bsPulse { 0%, 100% { opacity: .35; } 50% { opacity: 1; } }
    .bs-rise { animation: bsRise 300ms ease-in-out both; }
    .bs-pulse { animation: bsPulse 1000ms ease-in-out infinite; }
    @media (prefers-reduced-motion: reduce) { .bs-rise, .bs-pulse { animation: none; } }
  </style>

  <header class="mx-auto flex w-full max-w-[1024px] items-center justify-between gap-4 px-6 py-6">
    <span class="text-[18px] leading-none" [style.font-family]="brand.fontHeading">book-angular-springboot</span>
    <button uiButton variant="ghost" size="sm" class="min-h-[44px] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:[outline-color:var(--ring)]"
            (click)="navigate('sign-in')">Sign in</button>
  </header>

  <hr uiSeparator class="mx-auto w-full max-w-[1024px]" [style.border-color]="hairline" />

  <main class="mx-auto grid w-full max-w-[1024px] items-start gap-6 px-6 pb-10 pt-6 lg:grid-cols-[minmax(0,1fr)_minmax(0,420px)] lg:gap-10">

    <div class="lg:col-start-1 lg:row-start-1">
      <h1 class="text-[24px] leading-tight" [style.font-family]="brand.fontHeading">Start your bookshelf</h1>
      <p class="mt-4 max-w-[52ch] text-[16px] leading-relaxed" [style.color]="brand.neutralColor">
        One account, your shelves, nobody else's. Create it with an email address and a password, then
        put the first book on a shelf. Every shelf holds up to 50 books.
      </p>
    </div>

    <section class="lg:col-start-2 lg:row-start-1 lg:row-span-2">
      <div uiCard class="overflow-hidden rounded-[6px]"
           [style.border-color]="hairline"
           [style.box-shadow]="'rgba(0, 0, 0, 0.12) 0px 2px 4px 0px, rgba(0, 0, 0, 0.08) 0px 8px 12px 0px'">

        @if (done()) {
          <div uiCardContent class="bs-rise p-6">
            <ui-icon name="CheckCircle" class="h-6 w-6" aria-hidden="true"></ui-icon>
            <h2 uiCardTitle class="mt-4 text-[21px]" [style.font-family]="brand.fontHeading">Account created</h2>
            <p class="mt-2 text-[14px] leading-relaxed" [style.color]="brand.neutralColor">
              You are signed in as <span class="font-medium" [style.color]="brand.primaryColor">{{ createdEmail() }}</span>.
              Your first shelf is waiting to be named.
            </p>
            <ul class="mt-6 space-y-2 text-[13px]" [style.color]="brand.neutralColor">
              <li class="flex gap-2">
                <ui-icon name="Check" class="mt-[2px] h-4 w-4 shrink-0" aria-hidden="true"></ui-icon>
                <span>Your password was stored only as a salted hash. It is never shown or sent back.</span>
              </li>
              <li class="flex gap-2">
                <ui-icon name="Clock" class="mt-[2px] h-4 w-4 shrink-0" aria-hidden="true"></ui-icon>
                <span>This session ends after {{ sessionDays() }} days without activity, then you sign in again.</span>
              </li>
            </ul>
            <button uiButton class="mt-6 min-h-[44px] w-full focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:[outline-color:var(--ring)]"
                    [style.background-color]="brand.primaryColor" [style.color]="brand.backgroundColor"
                    (click)="navigate('shelves')">Go to my shelves</button>
          </div>
        } @else {
          <div uiCardHeader class="p-6 pb-0">
            <h2 uiCardTitle class="text-[21px]" [style.font-family]="brand.fontHeading">Create your account</h2>
            <p uiCardDescription class="mt-2 text-[14px]" [style.color]="brand.neutralColor">
              No email confirmation, no card. You are reading your shelves in under a minute.
            </p>
          </div>

          <div uiCardContent class="p-6">
            @if (formError()) {
              <div role="alert" class="bs-rise mb-4 flex gap-2 rounded-[6px] border p-3 text-[13px] leading-relaxed"
                   [style.border-color]="hairline" [style.background-color]="tint">
                <ui-icon name="AlertCircle" class="mt-[2px] h-4 w-4 shrink-0" aria-hidden="true"></ui-icon>
                <span>{{ formError() }}</span>
              </div>
            }

            <form novalidate (ngSubmit)="submit()">
              <div>
                <label uiLabel for="email" class="text-[13px] font-medium">Email address</label>
                <p id="email-hint" class="mt-1 text-[13px]" [style.color]="brand.neutralColor">You will sign in with this address.</p>
                <input uiInput id="email" name="email" type="email" autocomplete="email" maxlength="254"
                       class="mt-2 min-h-[44px] w-full rounded-[6px] text-[16px] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:[outline-color:var(--ring)]"
                       [style.border-color]="emailError() ? brand.primaryColor : hairline"
                       [attr.aria-invalid]="emailError() ? 'true' : null"
                       [attr.aria-describedby]="emailError() ? 'email-error' : 'email-hint'"
                       [(ngModel)]="email" />
                @if (emailError()) {
                  <p id="email-error" class="mt-2 flex gap-2 text-[13px] font-medium leading-relaxed">
                    <ui-icon name="AlertCircle" class="mt-[2px] h-4 w-4 shrink-0" aria-hidden="true"></ui-icon>
                    <span>{{ emailError() }}</span>
                  </p>
                }
                @if (emailTaken()) {
                  <button type="button" uiButton variant="link" size="sm"
                          class="mt-1 min-h-[44px] px-0 text-[13px] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:[outline-color:var(--ring)]"
                          (click)="navigate('sign-in')">Sign in with this address instead</button>
                }
              </div>

              <div class="mt-4">
                <div class="flex items-baseline justify-between gap-4">
                  <label uiLabel for="password" class="text-[13px] font-medium">Password</label>
                  <button type="button" uiButton variant="ghost" size="sm"
                          class="h-auto min-h-[44px] px-2 text-[13px] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:[outline-color:var(--ring)]"
                          [attr.aria-pressed]="showPassword()"
                          (click)="showPassword.set(!showPassword())">{{ showPassword() ? 'Hide' : 'Show' }}</button>
                </div>
                <p id="password-hint" class="mt-1 text-[13px]" [style.color]="brand.neutralColor">At least 10 characters. Mix in a number or a symbol.</p>
                <input uiInput id="password" name="password" [attr.type]="showPassword() ? 'text' : 'password'"
                       autocomplete="new-password" maxlength="128"
                       class="mt-2 min-h-[44px] w-full rounded-[6px] text-[16px] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:[outline-color:var(--ring)]"
                       [style.border-color]="passwordError() ? brand.primaryColor : hairline"
                       [attr.aria-invalid]="passwordError() ? 'true' : null"
                       [attr.aria-describedby]="passwordError() ? 'password-error' : 'password-hint password-strength'"
                       [(ngModel)]="password" />

                <div class="mt-2 flex items-center gap-2" aria-hidden="true">
                  @for (seg of segments; track seg) {
                    <span class="h-[4px] flex-1 rounded-full transition-colors duration-200 ease-in-out"
                          [style.background-color]="seg <= strength().score ? brand.primaryColor : hairline"></span>
                  }
                </div>
                <p id="password-strength" class="mt-2 text-[13px] tabular-nums" [style.color]="brand.neutralColor"
                   style="font-variant-numeric: tabular-nums;">
                  {{ strength().label }}. {{ password().length }} of 128 characters.
                </p>

                @if (passwordError()) {
                  <p id="password-error" class="mt-2 flex gap-2 text-[13px] font-medium leading-relaxed">
                    <ui-icon name="AlertCircle" class="mt-[2px] h-4 w-4 shrink-0" aria-hidden="true"></ui-icon>
                    <span>{{ passwordError() }}</span>
                  </p>
                }
              </div>

              <div class="mt-4 flex items-start gap-3 py-2">
                <input type="checkbox" uiCheckbox id="keep" name="keep" class="mt-[2px] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:[outline-color:var(--ring)]"
                       [(ngModel)]="keepSignedIn" />
                <label uiLabel for="keep" class="text-[13px] font-normal leading-relaxed" [style.color]="brand.neutralColor">
                  Keep me signed in on this browser. Sessions end after {{ sessionDays() }} days of inactivity either way.
                </label>
              </div>

              <button uiButton type="submit" [disabled]="pending()"
                      class="mt-4 min-h-[44px] w-full rounded-[6px] text-[14px] transition-opacity duration-200 ease-in-out disabled:opacity-60 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:[outline-color:var(--ring)]"
                      [style.background-color]="brand.primaryColor" [style.color]="brand.backgroundColor">
                @if (pending()) {
                  <span class="flex items-center justify-center gap-2">
                    <span class="bs-pulse inline-block h-[6px] w-[6px] rounded-full" [style.background-color]="brand.backgroundColor" aria-hidden="true"></span>
                    Creating your account
                  </span>
                } @else {
                  <span>Create account</span>
                }
              </button>
            </form>
          </div>

          <div uiCardFooter class="flex flex-col items-start gap-2 border-t p-6" [style.border-color]="hairline">
            <p class="text-[13px] leading-relaxed" [style.color]="brand.neutralColor">
              Your password is stored only as a salted hash, never as text, and is never emailed back to you.
            </p>
            <p class="text-[14px]">
              <span [style.color]="brand.neutralColor">Already have an account?</span>
              <button uiButton variant="link" size="sm"
                      class="min-h-[44px] px-2 text-[14px] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:[outline-color:var(--ring)]"
                      (click)="navigate('sign-in')">Sign in</button>
            </p>
          </div>
        }
      </div>
    </section>

    <section class="lg:col-start-1 lg:row-start-2" aria-labelledby="preview-heading">
      <div class="rounded-[6px] border border-l-[6px] p-6"
           [style.border-color]="hairline" [style.border-left-color]="brand.primaryColor">
        <h2 id="preview-heading" class="text-[18px]" [style.font-family]="brand.fontHeading">A shelf looks like this</h2>
        <p class="mt-1 text-[13px]" [style.color]="brand.neutralColor">
          Shelf: To read in winter. 3 of 50 books, newest first.
        </p>
        <ul class="mt-4" style="font-variant-numeric: tabular-nums;">
          @for (book of preview; track book.title) {
            <li class="flex items-center justify-between gap-4 border-t py-3 first:border-t-0 first:pt-0"
                [style.border-color]="hairline">
              <span class="min-w-0">
                <span class="block truncate text-[14px] font-medium">{{ book.title }}</span>
                <span class="block truncate text-[13px]" [style.color]="brand.neutralColor">{{ book.author }}, added {{ book.added }}</span>
              </span>
              @if (book.read) {
                <span uiBadge variant="secondary" class="shrink-0 rounded-full text-[13px]">
                  <ui-icon name="Check" class="mr-1 h-4 w-4" aria-hidden="true"></ui-icon>Read
                </span>
              } @else {
                <span uiBadge variant="outline" class="shrink-0 rounded-full text-[13px]">Not read</span>
              }
            </li>
          }
        </ul>
      </div>
    </section>
  </main>

  <footer class="mx-auto w-full max-w-[1024px] border-t px-6 py-6 text-[13px]" [style.border-color]="hairline">
    <p [style.color]="brand.neutralColor">
      book-angular-springboot. Shelves and books are visible only to the account that created them.
    </p>
  </footer>
</div>
`;

@Component({
  selector: "app-sign-up-screen",
  imports: [...UI_KIT, FormsModule],
  template,
})
export default class Screen extends ScreenBase {
  email = signal('');
  password = signal('');
  keepSignedIn = signal(true);
  showPassword = signal(false);
  pending = signal(false);
  done = signal(false);
  createdEmail = signal('');
  emailError = signal('');
  emailTaken = signal(false);
  passwordError = signal('');
  formError = signal('');
  sessionDays = signal(14);

  segments = [1, 2, 3];

  registered = ['jonas.hald@posteo.de', 'mira.okafor@runbox.com', 'ingrid.sato@posteo.net'];

  preview = [
    { title: 'Piranesi', author: 'Susanna Clarke', added: '9 Dec', read: false },
    { title: 'The Wager', author: 'David Grann', added: '2 Dec', read: true },
    { title: 'Tomorrow, and Tomorrow, and Tomorrow', author: 'Gabrielle Zevin', added: '24 Nov', read: true }
  ];

  strength = computed(() => {
    const value = this.password();
    if (!value.length) return { score: 0, label: 'Strength shows once you type' };
    let score = 0;
    if (value.length >= 10) score = score + 1;
    if (value.length >= 14) score = score + 1;
    if (/[^A-Za-z]/.test(value) && /[A-Za-z]/.test(value)) score = score + 1;
    if (value.length < 10) return { score: 0, label: 'Too short to accept' };
    if (score <= 1) return { score: 1, label: 'Workable' };
    if (score === 2) return { score: 2, label: 'Good' };
    return { score: 3, label: 'Strong' };
  });

  get hairline() {
    return 'color-mix(in srgb, ' + this.brand.primaryColor + ' 14%, transparent)';
  }

  get tint() {
    return 'color-mix(in srgb, ' + this.brand.primaryColor + ' 5%, transparent)';
  }

  submit() {
    if (this.pending()) return;
    const address = this.email().trim();
    const secret = this.password();

    this.emailError.set('');
    this.passwordError.set('');
    this.formError.set('');
    this.emailTaken.set(false);

    let valid = true;

    if (!address) {
      this.emailError.set('Enter the email address you want to sign in with.');
      valid = false;
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(address)) {
      this.emailError.set('Check this address. It needs the shape name@domain.com.');
      valid = false;
    }

    if (!secret) {
      this.passwordError.set('Choose a password. Nothing else is needed to sign up.');
      valid = false;
    } else if (secret.length < 10) {
      this.passwordError.set('Use at least 10 characters. Yours has ' + secret.length + '.');
      valid = false;
    } else if (address && secret.toLowerCase() === address.toLowerCase()) {
      this.passwordError.set('Pick a password that is not your email address.');
      valid = false;
    }

    if (!valid) return;

    this.pending.set(true);
    setTimeout(() => {
      this.pending.set(false);
      if (this.registered.indexOf(address.toLowerCase()) > -1) {
        this.emailTaken.set(true);
        this.emailError.set('That email is already in use.');
        this.formError.set('The account was not created: an account already uses that email. Everything you typed is still here.');
        return;
      }
      this.createdEmail.set(address);
      this.done.set(true);
    }, 800);
  }
}
