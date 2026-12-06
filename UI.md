# StreamNest UI system

StreamNest is a media library, so the interface borrows from editorial film
programming rather than from a generic streaming grid. The design is warm,
quiet and poster-first: deep ink surfaces let artwork carry the screen, while a
saffron accent and a serif display face give the app its own voice.

## Colour

| Token | Dark | Role |
| --- | --- | --- |
| `primaryBlackBackground` | `#0B0907` | App background |
| `primaryGrayBackground` | `#12100D` | Slightly raised screens |
| `iconGrayBackground` | `#1C1712` | Navigation dock and toolbars |
| `boxItemBackground` | `#191510` | Cards, fields and sheets |
| `surfaceStroke` | `#332B22` | Hairline borders |
| `textColor` | `#F5EFE4` | Primary text |
| `grayTextColor` | `#A89C8C` | Secondary text and icons |
| `colorPrimary` | `#F2B35C` | Saffron accent, primary actions |
| `colorOngoing` | `#A8C3A1` | Progress and watched states |
| `colorAccent` | `#E2684A` | Destructive and live states |

Light mode uses warm paper (`#FBF7EF`, `#F3EDE2`, `#F1E9DC`) with the same
saffron accent and a dark ink text colour. AMOLED uses pure black while keeping
the warm text and accent.

## Type

StreamNest uses the **iOS 16 San Francisco** family, the same regular-spine
system type Apple uses on iPhone.

- **SF Pro Display** is used for screen titles, hero titles, section headers and
  settings categories.
- **SF Pro Text** is used for body copy, labels, metadata, buttons, fields,
  chips and player controls.

The bundled files are subset to Latin, Greek and Cyrillic, which keeps the whole
family under 2 MB instead of shipping six full 2 MB desktop fonts.

The scale is intentionally narrow:

| Role | Size | Face |
| --- | --- | --- |
| Screen title | 32sp | SF Pro Display regular |
| Section title | 23sp | SF Pro Display regular |
| Hero title | 30sp | SF Pro Display regular |
| Card title | 13sp | SF Pro Text semibold |
| Body | 14-16sp | SF Pro Text regular |
| Meta | 12sp | SF Pro Text medium |

## Shape and spacing

- Screen gutter: `20dp`.
- Section gap: `28-30dp`.
- Poster cards: `18dp` radius plus a `1dp` hairline border.
- Hero: full-bleed `500dp` with a `32dp` bottom radius.
- Fields and action buttons: fully rounded pills.
- Sheets and dialogs: `24-28dp` radius.
- Navigation: a floating dock with `12dp` outer margin and `28dp` radius.

## Components

- **Navigation dock**: five custom 24dp line icons. The active item uses a soft
  saffron indicator behind the icon and saffron tint. Labels stay visible.
- **Home**: full-height hero with a floating brand capsule, left aligned
  editorial title, saffron play action, and pill search below the artwork.
- **Cards**: poster first, with a warm scrim and compact metadata. Library cards
  put the title below the poster; search and home cards keep it over the image.
- **Sections**: sentence-case SF Pro Display headings without decorative rules.
- **Settings**: the main screen is a stack of rounded category rows, followed
  by preference screens with bold SF Pro Text titles and secondary summaries.
- **Downloads**: an editorial header with a device storage meter, an open file
  action and a saffron stream action. Saved titles use poster rows with a
  Series or Movie label, episode count and size, and the queue sits in a
  floating pill above the navigation dock.
- **Empty states**: SF Pro Display copy, saffron icon, and a clear next action.

## Logo

The StreamNest mark is a play triangle woven from three separate twigs. The
open corners and the three warm tones keep it hand-made rather than a stock
play button, and the gaps disappear cleanly at launcher size.

- `ic_launcher_foreground.xml` is the padded adaptive foreground.
- `ic_launcher_background_gradient.xml` is the deep ink radial glow.
- `ic_cloudstream_monochrome.xml` is the themed icon layer.
- `ic_streamnest_mark.xml` is the tight crop used inside the app, where the
  adaptive padding would make the mark too small.
- Legacy PNG launcher icons are generated from the same three twigs.

## Rules

- Never use the old teal or navy values directly. Use theme attributes.
- Never hardcode white text over app surfaces. White is reserved for artwork
  overlays and the player.
- Keep body text at `12sp` or larger.
- Keep touch targets at `44dp` or larger.
- Use the saffron accent for one primary action per screen, not for every icon.
- Prefer space and type hierarchy over extra borders, badges and dividers.
- Keep the bundled SF Pro files subset so the APK stays light.
