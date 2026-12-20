HOW TO ADD VERIFIED MARATHI ADHYAY TEXT
=======================================
Drop files named `adhyay_01.json` through `adhyay_21.json` right into this folder:
  app/src/main/assets/granth/

Expected JSON schema (UTF-8, Marathi text ONLY):
{
  "number": 1,
  "titleMarathi": "अध्याय १",
  "subtitleMarathi": "Optional chapter subtitle",
  "hasVerifiedText": true,
  "pages": [
    "Page 1 Marathi ovi/verses...",
    "Page 2 Marathi ovi/verses..."
  ]
}

The app automatically reads each file, enables "1 Page / Day" pagination,
saves reading bookmarks, plays the opening temple bell, and plays the
ending arzav music when completed.
