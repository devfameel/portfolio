# Replace the studio avatar

The shipped character uses Fameel’s two photos. The FY desk figure is the built-in fallback for a missing scene.

1. Put your replacement illustrations in this folder. Use a wide introduction, a tighter phone crop, a coffee-break portrait, an over-the-shoulder workstation, and a standing closing shot. Keep the outfit and lighting consistent.
2. In `frontend/src/data/publicPortfolio.ts`, set the paths in `avatarAssets`. Paths start with `/assets/avatar/`. For `aboutFigure`, export a WebP with transparency. The full `about` image also serves as the static view.
3. For a single real photo, set `photoUrl` in the same data file. It appears in About. The laptop screen alignment for new workstation art is documented in `frontend/README.md`.

The original generation instructions are in `frontend/artwork-prompts.md`.
