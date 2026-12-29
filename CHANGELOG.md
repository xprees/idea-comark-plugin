# Changelog

## [Unreleased]

## [2026.3.33] - 2026-12-29

### Added

- The Nuxt Studio style supports nuxt-studio 1.8.2, which moved to comark 0.9.2, alongside 1.8.0. Projects without nuxt-studio
  and projects on 1.8.2 or later get 1.8.2's output, for example explicit heading ids kept (`## Title {#custom}`), inline code

  fenced with as many backticks as it needs, empty link destinations written `[text](<>)` and `<` escaped in raw HTML text;
  projects on 1.8.0 or 1.8.1 keep 1.8.0's

### Changed

- Where an inline component may start follows the "Read components like" setting. Nuxt Content (the default) follows remark-mdc:
  the colon must start the text or follow whitespace or one of `[ * _ (`, so `(:badge[New])` is a component and `]:x`, `}:x`,
  `):x` and `>:x` are not. Comark follows comark 0.10, which also allows `( " '`, `] } ) >`, Unicode whitespace, opening
  brackets and quotation marks
- Component names no longer contain `$`, like in remark-mdc and comark 0.11, so `Costs :$5` is plain text
- The Nuxt Studio style's database-path check filters props like `@nuxtjs/mdc` 0.23.7, which Nuxt Content 3.17.1 installs:
  props that only start with "on" (`only`, `once`) are kept, `as` and `is` must name a safe tag (`as="script"` is dropped), a
  bound URL (`:href='"/docs"'`) is checked as its value, and `to`, `from`, `by` and nested objects are checked too

### Fixed

- Markdown files could stay plain Markdown after updating the project's dependencies (for example Nuxt Content and Nuxt Studio)
  while the IDE was running: files parsed while `package.json` was being rewritten kept that language until the IDE restarted.
  Every Markdown file in a directory whose decision changes is now re-parsed, not only the open ones, decisions made during an
  update aren't kept, and changes inside `node_modules` no longer re-check the project
- The documentation popup of a component lists its props one per line (name, type, required, default, description) instead of a
  table, which the popup squeezed into a column of word fragments
- A package that lists only `nuxt-studio` (Nuxt Content coming from a layer or the workspace root) is recognized as Nuxt Content

## [2026.3.26] - 2026-11-22

### Added

- *Settings › Languages & Frameworks › Comark › Nuxt Studio version* chooses the nuxt-studio release the Nuxt Studio style writes
  for. **Automatic**, the default, follows the release the project uses (the newest supported one not newer than it), and the
  newest supported release in projects without nuxt-studio
- Nuxt Studio style: collection schemas imported by name from the project's own files (`import { pageSchema } from './schemas'`
  in `content.config.ts`, also through further imports) are read, so their fields and defaults get Studio's front matter rules;
  editing the imported file takes effect without touching the configuration
- Imported prop types resolve through the `paths` of the project's `tsconfig.json` too (`import type { Props } from
  '#shared/types/alert'`), following the configurations it `extends` and, for Nuxt 4's solution-style setup, the ones it
  `references`, so the aliases Nuxt writes to `.nuxt/` (`#shared`, custom `alias` entries) work once `nuxi prepare` has run
- Moving a component's `.vue` file, or a directory of components, to another directory (*Refactor › Move*) updates its usages in
  Comark files to the name the new location gives (`components/base/Button.vue` moved to `components/ui/` turns `::base-button`
  into `::ui-base-button`); renaming a directory of components does the same. Moves inside `components/content/` keep the names,
  since Nuxt Content registers that directory without path prefixes

## [2026.3.23] - 2026-11-21

### Fixed

- Links to the `id` of inline HTML (`<a id="top"></a>`, `<span id="x">`) or the `name` of an `<a>` in a Comark file are no longer
  reported as unresolved anchors

## [2026.3.21] - 2026-11-17

### Fixed

- The translation switcher in the editor's top-right corner showed two drop-down arrows; it now shows one, after the locale

## [2026.3.18] - 2026-11-17

### Added

- Translation switcher for localized content (`content/pages/en/` next to `content/pages/cs/`): a button in the editor's top-right
  corner shows the page's locale and lists its translations to switch to, open side by side, or create when missing. Pages pair
  by the same path, a front matter `counterpart` key (stem, slug or path) or a string map in `content.config.ts`; locales come
  from `i18n.locales`, the settings or sibling locale directories. Also *Navigate › Switch to Translation*, *Related Symbol*, and
  a *Missing translation* inspection whose fix creates the page. Configured in *Settings › Languages & Frameworks › Comark ›
  Translations* (on/off, locales, front matter keys)

## [2026.3.17] - 2026-11-16

### Fixed

- Route links in projects with several Nuxt Content collections: routes follow each page collection's `include`, `exclude`,
  `cwd` and `prefix` in `content.config.ts` (`/threats/phishing` for `threats/en/01.phishing.md` with `prefix: '/threats'`), and a
  `path:` in a page's front matter, as Nuxt Content builds them
- Nuxt Studio style: collection schemas held in variables (`const pageSchema = z.object({...})`) and changed with `.extend()`,
  `.merge()`, `.omit()`, `.pick()` or `.passthrough()` are read, so their fields and defaults get Studio's front matter rules

## [2026.3.15] - 2026-11-13

### Fixed

- Custom style: with an indent size of 4 or more, components that contain other components ignored the props choice and the
  other options (a YAML props block turned back into inline props); they now get them, nested by Studio's two spaces

## [2026.3.14] - 2026-11-12

### Added

- *Code Style › Comark › Style*, Custom style: *Component props* picks how block components write their props: always inline
  (`::card{title="A" icon="i-x"}`, any number of props), always in a YAML props block, or inline up to a number of props (Nuxt
  Studio's rule, up to 3). Object and array props always use a YAML block. In `.editorconfig`: `ij_comark_props_layout =
  inline`, `block` or `up_to`

### Changed

- Nuxt Studio style: blocks that Studio's code editor rewrites because a damaged block before them runs into them (a kept
  raw HTML block or `::a` component swallowing the next heading, for example) are now reported with *Nuxt Studio will rewrite
  this*, naming the line of the block that causes it. The formatter finds them by running its exact port of the code editor's
  save on its own output. Against the real nuxt-studio 1.8.0, the documents of the test corpora that Studio changes outside the
  reported blocks drop from 138 to 40, none of them on the code editor's path
- The raw HTML warning says when a tag is never closed (`<Counter />` included, since HTML ignores the `/>` of a non-void
  element): Studio's database path puts everything after it inside that element. The footnote warning says the definitions move
  to a section at the end of the document

### Fixed

- *Code Style › Comark › Style*: a number typed into *Inline props, at most* or *Blank lines between blocks* is now saved when you
  click OK or Apply right away; before, it was taken only after Enter or leaving the field, so Reformat Code kept the old value

## [2026.3.10] - 2026-11-12

### Added

- *Code Style › Comark › Style*: Reformat Code can write the **Nuxt Studio** style, next to the VS Code formatter (the default).
  The result is a form Nuxt Studio's code editor keeps unchanged when it saves the file, and its visual editor too wherever the
  engine can emulate that save path (other blocks are reported as not checked). Content Studio would damage is kept as written.
  The front matter is completed by Studio's data rules for the file's collection in `content.config.ts`: title and description
  added, keys in Nuxt Content's column order with schema defaults, `navigation: true`, nulls and empty lists dropped
- A **Custom** variant of the Nuxt Studio style: bullet and ordered list markers, emphasis and strong markers, fence character,
  blank lines between blocks, props inline or as YAML, prop order, front matter rules (Studio's, re-dump only, or kept) and
  indent size. Stored in the code style scheme and readable from `.editorconfig` (`ij_comark_style_preset = nuxt_studio`, ...).
  Selection reformat rewrites only the blocks it touches, formatter off/on markers are honoured, and a whole-file reformat in
  the Studio styles converts the file to `\n` line breaks without a BOM
- *Nuxt Studio will rewrite this* inspection (Nuxt Studio and Custom styles): marks the blocks Reformat Code keeps as written
  because Studio would damage them on save (raw HTML, HTML comments, reference links, table alignment, heading ids, YAML
  comments, ...) and says what Studio would do, with fixes to remove table alignment or a heading id, or to suppress the warning
  for the block with formatter off/on comments; blocks the formatter could not check against Studio's database path get a
  weaker "Nuxt Studio may rewrite this" note
- *Emoji shortcode or character reference Nuxt Studio converts* inspection (Nuxt Studio and Custom styles): `:rocket:`,
  `&copy;` and similar, with a fix that writes the character Studio writes
- A banner on Comark files in the Studio styles when the project uses another nuxt-studio (or comark) version than the one the
  style matches (nuxt-studio 1.8.0, comark 0.7.0), read from `package.json` and the npm, pnpm, Yarn or Bun lockfile; dismissible
  per version
- Projects that depend on nuxt-studio and still use the VS Code style (and do not set the preset in `.editorconfig`) are
  offered the Nuxt Studio style once (*Use Nuxt Studio style*, *Not now*, *Don't ask again*)

## [2026.3.8] - 2026-11-11

### Added

- `Prose*` components can be written without the prefix (`::accordion-item` for `ProseAccordionItem`), as Comark and Nuxt UI
  resolve them: completion offers the short name (typing `prose-` keeps the prefix), and both names are known to the inspection,
  navigation, Find Usages and Rename

## [2026.3.5] - 2026-11-11

### Added

- *Read components like* setting: Nuxt Content and Nuxt Studio (remark-mdc, the default) or the comark parser
- Nuxt image paths (`/images/hero.webp`) in images, reference definitions, image-like component attributes and props, and front
  matter (`image`, `seo.image`, `og:image`) resolve to the Nuxt Image directory and the `public/` directories of the app and its
  layers, understanding `srcDir`, `image.dir`, `dir.public`, `app.baseURL`, `app.cdnURL`, `/_ipx/` and `image.alias`
- Go to Declaration, completion with thumbnails and pixel sizes, and quick documentation with a preview for image paths
- Find Usages of image files, and Rename and Move of image files and directories update the image paths in Comark files
- *Missing Nuxt image* inspection with a fix to the closest existing image; the Markdown plugin no longer reports these paths as
  unresolved files
- The preview shows images from the Nuxt image directories (optionally from the CDN) and image props of components as thumbnails
- *Images* settings: on/off, image directories that replace the detected ones, a CDN URL, CDN images in the preview, and the
  directories detected for the current project

### Fixed

- Nested components indented four or more spaces (Reformat Code with an indent size of 4, e.g. from EditorConfig) are components
  again, as Nuxt Content renders them, instead of code blocks that broke highlighting, folding and the preview

## [2026.3.2] - 2026-11-11

### Added

- Installs, updates and uninstalls without an IDE restart; open Markdown files switch to Comark (and back) right away

### Fixed

- No more deprecated API usage reported by the Plugin Verifier for IDE 2026.3 (Markdown parser calls, dynamic plugin listener)

## [2026.3.0] - 2026-11-11

First release: Comark (Components in Markdown, formerly MDC) support for JetBrains IDEs 2026.1 and newer, on top of the bundled
Markdown plugin.

### Added

- `.mdc` files are always Comark; `.md` files are Comark in the content directories (`content/`, collection sources of
  `content.config.ts`) of packages that depend on Nuxt Content, Nuxt MDC, Comark, Docus or Nuxt UI Pro, so `README.md` and other
  Markdown files stay plain Markdown (or all `.md` files, or none), with a setting for the Nuxt Content configuration file and
  exclusion patterns for files and directories
- Parsing of block components and nested components, YAML props blocks (`---` and `` ```yaml [props] ``), named slots,
  attributes, inline components, spans and bindings, following the comark reference parser (components inside list items stay
  in the list, as in comark)
- Comark files keep every Markdown plugin feature (preview, structure view, lists, tables, header anchors, code fence injection,
  HTML blocks, TODOs) and show the Comark logo as their file icon
- Syntax highlighting with colour settings, and inspections for unclosed components and ignored text after an opener
- Folding, `::` pair matching, YAML editing in props blocks, live templates from the VS Code extension's snippets, auto-closing of
  components on Enter, breadcrumbs, sticky lines and a structure view with components and slots
- Spellchecking of component content and attribute values
- *Reformat Code* with a port of the VS Code extension's formatter: `@nuxtlabs/monarch-mdc` 0.10.0, checked byte for byte
  against the original on 58,766 cases. The Comark VS Code extension 0.6.2 (`Nuxt.mdc`) ships monarch-mdc 0.9.0, whose
  formatter gives identical output on all of them (the two versions differ only in syntax highlighting rules)
- Deliberate differences from VS Code where its formatter would change what a document says: indented code blocks, tabs in code
  fences and hard line breaks are kept, and components inside list items stay in the list item
- Enter and *Auto-Indent Lines* indent the same way as *Reformat Code*; a Comark code style page (indent 2 by default,
  EditorConfig wins); *Do not format* entries and `<!-- @formatter:off -->` / `@formatter:on` markers are honoured
- Completion of component names, props (including values from string unions and type aliases) and slot names, Go to Declaration
  to the `.vue` file, prop and `<slot>`, and quick documentation
- Components from Vue SFCs in `components/` (Nuxt and Nuxt Content naming), `.nuxt/component-meta.mjs` / `.json` from current
  nuxt-component-meta versions, and an optional metadata URL; props from `defineProps` type literals, local or imported
  interfaces and type aliases (relative paths and the Nuxt `~/`, `@/`, `~~/`, `@@/` aliases), runtime props, `withDefaults`
  and the options API. No Vue plugin needed
- Find Usages and Rename for components: renaming a `.vue` file updates every usage in the style it was written in
- *Unknown Comark component* inspection (off by default; HTML elements used as components are not reported)
- Nuxt Content route links (`/guide/install#setup`) resolve to their content files, with anchors and route completion; links to
  comark heading ids and `{#id}` / `id` attributes resolve too
- Components, props and slots render as labelled blocks in the built-in Markdown preview

[Unreleased]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.33...HEAD
[2026.3.33]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.26...2026.3.33
[2026.3.26]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.23...2026.3.26
[2026.3.23]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.21...2026.3.23
[2026.3.21]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.18...2026.3.21
[2026.3.18]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.17...2026.3.18
[2026.3.17]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.15...2026.3.17
[2026.3.15]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.14...2026.3.15
[2026.3.14]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.10...2026.3.14
[2026.3.10]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.8...2026.3.10
[2026.3.8]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.5...2026.3.8
[2026.3.5]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.2...2026.3.5
[2026.3.2]: https://github.com/xprees/idea-comark-plugin/compare/2026.3.0...2026.3.2
[2026.3.0]: https://github.com/xprees/idea-comark-plugin/commits/2026.3.0
