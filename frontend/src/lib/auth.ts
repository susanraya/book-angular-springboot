import { inject } from "@angular/core";
import { Router, type CanActivateFn } from "@angular/router";

import { api } from "@/api/client";

/**
 * Guards every application route other than sign-in and sign-up (AC-006, NFR-002).
 * Confirms the session is valid by calling GET /me; a signed-out visitor (no token, or
 * a token the backend rejects) is redirected to the sign-in page before the route's
 * component -- and the shelf or book data it would fetch -- ever renders.
 */
export const signedInGuard: CanActivateFn = async () => {
  const router = inject(Router);
  const { error } = await api.GET("/me");
  if (error) {
    return router.createUrlTree(["/sign-in"]);
  }
  return true;
};
