// @ts-nocheck -- generated from the approved design under its plain-JavaScript contract; not hand-written TypeScript.

import { Component, signal, computed } from "@angular/core";
import { FormsModule } from "@angular/forms";

import { api } from "@/api/client";
import { setSessionToken } from "@/lib/api";
import { ScreenBase } from "@/lib/screen-base";
import { UI_KIT } from "@/lib/ui";
const template = `
<div class="min-h-screen flex flex-col"
     [style.--bs-ink]="brand.primaryColor"
     [style.background-color]="brand.backgroundColor"
     [style.color]="brand.primaryColor"
     [style.font-family]="brand.fontBody">

  <style>
    .bs-focus:focus-visible { outline: 2px solid var(--bs-ink, currentColor); outline-offset: 2px; border-radius: 6px; }
    .bs-rise { animation: bs-rise 220ms ease-in-out both; }
    @keyframes bs-rise { from { opacity: 0; transform: translateY(4px); } to { opacity: 1; transform: none; } }
    .bs-dot { width: 4px; height: 4px; border-radius: 9999px; background: currentColor; animation: bs-blink 900ms ease-in-out infinite; }
    .bs-dot:nth-child(2) { animation-delay: 150ms; }
    .bs-dot:nth-child(3) { animation-delay: 300ms; }
    @keyframes bs-blink { 0%, 100% { opacity: .25; } 50% { opacity: 1; } }
    .bs-spine { transition: transform 300ms ease-in-out; }
    @media (prefers-reduced-motion: reduce) {
      .bs-rise { animation: none; }
      .bs-dot { animation: none; opacity: .6; }
      .bs-spine { transition: none; }
    }
  </style>

  <header class="w-full border-b" [style.border-color]="hair">
    <div class="mx-auto w-full max-w-[1024px] px-6 h-16 flex items-center justify-between gap-4">
      <span class="text-[18px]" [style.font-family]="brand.fontHeading">book-angular-springboot</span>
      <div class="flex items-center gap-3">
        <span class="hidden sm:inline text-[13px]" [style.color]="brand.neutralColor">No account yet?</span>
        <button uiButton variant="secondary" size="sm" class="bs-focus" (click)="navigate('sign-up')">Create account</button>
      </div>
    </div>
  </header>

  <main class="flex-1 w-full">
    <div class="mx-auto w-full max-w-[1024px] px-6 py-10">
      <div class="mx-auto w-full max-w-[420px]">

        <h1 class="text-[24px] leading-tight" [style.font-family]="brand.fontHeading">Open your bookshelf</h1>
        <p class="mt-3 text-[16px] leading-relaxed" [style.color]="brand.neutralColor">
          Sign in with the email and password you chose when you signed up. Your shelves and books are visible only to you.
        </p>

        <div class="mt-6 mb-6 border-b pb-2 flex items-end gap-1" [style.border-color]="hair" aria-hidden="true">
          @for (s of spines; track s.id) {
            <span class="bs-spine block rounded-[2px]"
                  [style.width]="s.w" [style.height]="s.h"
                  [style.background-color]="brand.primaryColor"
                  [style.opacity]="s.o"></span>
          }
        </div>

        @if (notice()) {
          <div class="bs-rise mb-6 rounded-[6px] border p-4 flex items-start gap-3"
               [style.border-color]="hair" [style.background-color]="softTint">
            <ui-icon name="Clock" class="h-4 w-4 mt-1 shrink-0" aria-hidden="true"></ui-icon>
            <div class="flex-1">
              <p class="text-[14px] font-medium">Your session expired</p>
              <p class="mt-1 text-[13px] leading-relaxed" [style.color]="brand.neutralColor">
                You were signed out after 30 minutes without activity. Sign in again to pick up where you left off.
              </p>
            </div>
            <button uiButton variant="ghost" size="sm" class="bs-focus shrink-0"
                    aria-label="Dismiss the session expired message" (click)="notice.set('')">
              <ui-icon name="X" class="h-4 w-4" aria-hidden="true"></ui-icon>
            </button>
          </div>
        }

        <div uiCard class="rounded-[6px]" [style.border-color]="hair">
          <div uiCardContent class="p-6">
            <form (ngSubmit)="submit()" novalidate>

              @if (status() === 'error') {
                <div class="bs-rise mb-4 rounded-[6px] border p-4 flex items-start gap-3"
                     [style.border-color]="strongHair" [style.background-color]="softTint"
                     role="alert">
                  <ui-icon name="AlertCircle" class="h-4 w-4 mt-1 shrink-0" aria-hidden="true"></ui-icon>
                  <div>
                    <p class="text-[14px] font-medium">Email or password is incorrect</p>
                    <p class="mt-1 text-[13px] leading-relaxed" [style.color]="brand.neutralColor">
                      We do not say which of the two is wrong, so nobody can test for registered addresses. Your email is still in the field below.
                    </p>
                    @if (attempts() >= 2) {
                      <p class="mt-2 text-[13px]">
                        Used a different address when you signed up?
                        <button uiButton variant="ghost" size="sm" class="bs-focus underline px-1" (click)="navigate('sign-up')">Create account</button>
                      </p>
                    }
                  </div>
                </div>
              }

              @if (status() === 'success') {
                <div class="bs-rise mb-4 rounded-[6px] border p-4 flex items-start gap-3"
                     [style.border-color]="strongHair" [style.background-color]="softTint">
                  <ui-icon name="CheckCircle" class="h-4 w-4 mt-1 shrink-0" aria-hidden="true"></ui-icon>
                  <div>
                    <p class="text-[14px] font-medium">Signed in</p>
                    <p class="mt-1 text-[13px]" [style.color]="brand.neutralColor">Opening your shelves.</p>
                  </div>
                </div>
              }

              <div class="mb-4">
                <label uiLabel for="signin-email" class="text-[14px]">Email</label>
                <input uiInput id="signin-email" name="email" type="email" autocomplete="email"
                       class="bs-focus mt-2 w-full h-11 text-[16px] rounded-[6px]"
                       [(ngModel)]="email"
                       [disabled]="submitting() || status() === 'success'"
                       [attr.aria-invalid]="fieldErrors().email ? 'true' : null"
                       [attr.aria-describedby]="fieldErrors().email ? 'signin-email-error' : null"
                       [style.border-color]="fieldErrors().email ? brand.primaryColor : null" />
                @if (fieldErrors().email) {
                  <p id="signin-email-error" class="bs-rise mt-2 text-[13px] flex items-center gap-2">
                    <ui-icon name="AlertCircle" class="h-4 w-4 shrink-0" aria-hidden="true"></ui-icon>
                    <span>{{ fieldErrors().email }}</span>
                  </p>
                }
              </div>

              <div class="mb-6">
                <div class="flex items-center justify-between gap-3">
                  <label uiLabel for="signin-password" class="text-[14px]">Password</label>
                  <button type="button" uiButton variant="ghost" size="sm"
                          class="bs-focus text-[13px] -mr-2"
                          [attr.aria-pressed]="showPassword()"
                          (click)="showPassword.set(!showPassword())">
                    {{ showPassword() ? 'Hide password' : 'Show password' }}
                  </button>
                </div>
                <input uiInput id="signin-password" name="password" autocomplete="current-password"
                       [type]="showPassword() ? 'text' : 'password'"
                       class="bs-focus mt-2 w-full h-11 text-[16px] rounded-[6px]"
                       [(ngModel)]="password"
                       [disabled]="submitting() || status() === 'success'"
                       [attr.aria-invalid]="fieldErrors().password ? 'true' : null"
                       [attr.aria-describedby]="fieldErrors().password ? 'signin-password-error' : null"
                       [style.border-color]="fieldErrors().password ? brand.primaryColor : null" />
                @if (fieldErrors().password) {
                  <p id="signin-password-error" class="bs-rise mt-2 text-[13px] flex items-center gap-2">
                    <ui-icon name="AlertCircle" class="h-4 w-4 shrink-0" aria-hidden="true"></ui-icon>
                    <span>{{ fieldErrors().password }}</span>
                  </p>
                }
              </div>

              <button type="submit" uiButton
                      class="bs-focus w-full h-11 text-[14px] rounded-[6px]"
                      [style.background-color]="brand.primaryColor"
                      [style.color]="brand.backgroundColor"
                      [disabled]="submitting() || status() === 'success'">
                @if (submitting()) {
                  <span class="flex items-center justify-center gap-2">
                    <span>Signing in</span>
                    <span class="flex items-center gap-1" aria-hidden="true">
                      <span class="bs-dot"></span><span class="bs-dot"></span><span class="bs-dot"></span>
                    </span>
                  </span>
                } @else {
                  <span>Sign in</span>
                }
              </button>

              <p class="sr-only" role="status" aria-live="polite">{{ liveMessage() }}</p>
            </form>
          </div>
        </div>

        <p class="mt-6 text-[14px]" [style.color]="brand.neutralColor">
          New to book-angular-springboot?
          <button uiButton variant="ghost" size="sm" class="bs-focus underline px-1" (click)="navigate('sign-up')">Create account</button>
        </p>

      </div>
    </div>
  </main>

  <footer class="border-t" [style.border-color]="hair">
    <div class="mx-auto w-full max-w-[1024px] px-6 py-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2">
      <p class="text-[13px]" [style.color]="brand.neutralColor" style="font-variant-numeric: tabular-nums;">
        Sessions close after 30 minutes without activity.
      </p>
      <p class="text-[13px]" [style.color]="brand.neutralColor">
        Passwords are stored only as a hash. One reader, one bookshelf.
      </p>
    </div>
  </footer>
</div>
`;

@Component({
  selector: "app-sign-in-screen",
  imports: [...UI_KIT, FormsModule],
  template,
})
export default class Screen extends ScreenBase {
  email = signal("");
  password = signal("");
  showPassword = signal(false);
  submitting = signal(false);
  status = signal("idle");
  attempts = signal(0);
  notice = signal("session-expired");
  fieldErrors = signal({ email: "", password: "" });

  spines = [
    { id: "s1", w: "7px", h: "22px", o: 0.18 },
    { id: "s2", w: "5px", h: "28px", o: 0.26 },
    { id: "s3", w: "9px", h: "18px", o: 0.14 },
    { id: "s4", w: "4px", h: "32px", o: 1 },
    { id: "s5", w: "7px", h: "24px", o: 0.2 },
    { id: "s6", w: "5px", h: "14px", o: 0.12 },
    { id: "s7", w: "8px", h: "26px", o: 0.22 },
  ];

  get hair() {
    return this.brand.primaryColor + "1F";
  }
  get strongHair() {
    return this.brand.primaryColor + "40";
  }
  get softTint() {
    return this.brand.primaryColor + "08";
  }

  liveMessage = computed(() => {
    if (this.submitting()) return "Checking your email and password.";
    if (this.status() === "error") return "Email or password is incorrect. Try again.";
    if (this.status() === "success") return "Signed in. Opening your shelves.";
    const fe = this.fieldErrors();
    if (fe.email || fe.password) return "The form has an error. Check the highlighted field.";
    return "";
  });

  async submit() {
    if (this.submitting() || this.status() === "success") return;

    const address = this.email().trim();
    const secret = this.password();
    const errors = { email: "", password: "" };

    if (!address) {
      errors.email = "Enter the email you signed up with.";
    } else if (address.indexOf("@") < 1 || address.lastIndexOf(".") < address.indexOf("@")) {
      errors.email = "That address is missing an @ or a domain. Check for a typo.";
    }
    if (!secret) {
      errors.password = "Enter your password.";
    }

    this.fieldErrors.set(errors);

    if (errors.email || errors.password) {
      this.status.set("idle");
      return;
    }

    this.notice.set("");
    this.status.set("idle");
    this.submitting.set(true);

    const { data, error } = await api.POST("/auth/sign-in", {
      body: { email: address, password: secret },
    });

    this.submitting.set(false);

    if (error) {
      this.attempts.set(this.attempts() + 1);
      this.status.set("error");
      this.password.set("");
      return;
    }

    setSessionToken(data.token);
    this.status.set("success");
    // AC-011: the plain-text password has done its job once sign-in succeeds; it is
    // never kept in memory, logged, or shown after this point.
    this.password.set("");
    setTimeout(() => this.navigate("shelves"), 700);
  }
}
