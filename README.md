# hubitat-welcomehomeapp

**Welcome Home Porch Light** is a Hubitat app. It turns the porch light on when someone arrives home after dark, or when the front door is unlocked, and turns it back off a few minutes later.

## Behavior

- **Triggers:** any of the selected presence sensors arriving, or the selected lock being unlocked. The lock is optional, so you can add it later.
- **Only when dark:** between sunset and sunrise, with adjustable offsets (default: 20 minutes before sunset to 20 minutes after sunrise). You can also limit it to certain modes.
- **Auto-off:** default 10 minutes. Another arrival restarts the timer.
- **Hands off manual use:** if the light was already on, the app leaves it alone and never turns it off. If someone turns it off, the app cancels its timer.

## Install

1. Hubitat → **Apps Code** → **New App** → **Import**, then paste this URL:
   ```
   https://raw.githubusercontent.com/metman2013/hubitat-welcomehomeapp/main/Welcome_Home_Porch_Light.groovy
   ```
   Click **Save**.
2. **Apps** → **Add User App** → **Welcome Home Porch Light**.
3. Pick the presence sensors, the light(s), and optionally the lock. Click **Done**.

You can add more than one instance with different settings, for example one for the garage light.

## Presence tips

- Use the Hubitat mobile app's geofence on each phone. Set location access to "Always" with precise location on.
- A radius of about 150–300 m usually turns the light on before you reach the door.
- On Android, turn off battery optimization for the Hubitat app.

## Updating

Apps Code → *Welcome Home Porch Light* → **Import** → **Import** → **Save**.
