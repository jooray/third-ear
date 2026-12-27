# Third Ear 0.1.12

- **Reading messages aloud recovers when text-to-speech fails.** If the phone's speech engine stopped answering, Third Ear could stay silent for every following message, including with the Read aloud button, until the app was restarted. It now gives up after a while, connects to the engine again and tries once more.
- **It says so when a message can't be read.** You get a short notice instead of silence, and a message that was to be read automatically or from the notification stays unread.

Signing certificate SHA-256: `79750fb49349ec3729be5a3e825507a15e47c6d987e854ae91d5d50a20b3a24d`
