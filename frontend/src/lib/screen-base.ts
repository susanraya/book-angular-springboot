import { inject } from "@angular/core";
import { Router } from "@angular/router";

import { api } from "@/api/client";
import { brand } from "@/lib/brand";
import { SIGN_IN_ROUTE, toPath } from "@/lib/navigate";

/**
 * What every screen extends: `navigate(route)` to move to another screen by its route
 * slug, and the approved `brand`, both usable in the screen's template and its class.
 */
export class ScreenBase {
  private readonly router = inject(Router);
  protected readonly brand = brand;

  protected navigate(route: string): void {
    void this.router.navigateByUrl(toPath(route));
  }

  /**
   * Confirms the current session is still valid before a screen that shows shelf or
   * book data renders it (AC-009, NFR-003). The router's `signedInGuard` only re-runs
   * when its route segment is (re-)entered; moving between screens that share an
   * already-active parent segment does not re-enter it, so a session that ended in
   * between -- sign-out, or expiry -- would otherwise go unnoticed until a full
   * reload. A screen that needs this calls it itself; an invalid session takes it
   * straight back to sign-in instead of rendering anything.
   */
  protected async requireSession(): Promise<void> {
    const { error } = await api.GET("/me");
    if (error) {
      this.navigate(SIGN_IN_ROUTE);
    }
  }
}
