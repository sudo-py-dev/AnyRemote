# Style

## Sizes and colors

- Space: 4, 8, 12, 16, 24, 32. Corners: 12 for everything a person presses, 20 for cards, 28 for sheets. All in `Tokens.kt`.
- Colors come from `MaterialTheme.colorScheme`. Blue is for the one main thing on a screen, red only for power and for removing.
- Dynamic color is off at first, so the app looks the same on every phone.
- Each thing a person presses is 48dp or more. Keys of a remote are 56dp or more, because people press without looking.

## Parts

| For | Use |
|---|---|
| The main action | `AppButton`, one on a screen |
| The other choice | `AppOutlinedButton`, or `AppTextButton` in a dialog |
| One of a few | `ChipChoice` |
| A key of a remote | `IconKey`, `TextKey`, `OptionKey`, `DPad`, `VolumeKey` |
| Nothing here, or a mistake | `Message`, with the button that helps |
| Loading | `LateLoading`: nothing in the first moment, so the screen does not blink |
| It worked, or undo | A snackbar. A new one replaces the old one |
| It cannot be undone | A dialog, and the button says what happens |

## Every screen

- Can be read in light, dark, Hebrew, 200% text, 320dp wide, sideways and on a tablet.
- Is at most 640dp wide, or in two parts. On its side, a remote has its keys next to each other.
- Text grows and goes to the next line. Nothing has a fixed height with text in it.

## Texts

- Short words, one sentence. Only the first letter is big: "Add remote".
- A button says what it does: "Remove", not "Yes".
- A mistake says what to do now, not whose fault it is.
- Hebrew speaks to everyone: "אפשר לנסות שוב", not "נסה שוב".
