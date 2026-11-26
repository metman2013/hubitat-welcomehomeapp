// Welcome Home Porch Light - Hubitat app
// Turns the porch light on when someone arrives (or the door is unlocked)
// after dark, then turns it back off after a few minutes - but only if this
// app was the one that turned it on.

definition(
    name: "Welcome Home Porch Light",
    namespace: "adam",
    author: "Adam",
    description: "Porch light on when someone arrives home after dark, auto-off after a few minutes",
    category: "Convenience",
    iconUrl: "",
    iconX2Url: "",
    singleInstance: false,
    importUrl: "https://raw.githubusercontent.com/metman2013/hubitat-welcomehomeapp/main/Welcome_Home_Porch_Light.groovy"
)

preferences {
    page(name: "mainPage", title: "Welcome Home Porch Light", install: true, uninstall: true) {
        section("Triggers") {
            input "people", "capability.presenceSensor", title: "When any of these arrive", multiple: true, required: false
            input "doorLock", "capability.lock", title: "...or this lock is unlocked (optional)", required: false
        }
        section("Light") {
            input "lights", "capability.switch", title: "Turn on these lights", multiple: true, required: true
            input "onMinutes", "number", title: "Turn back off after (minutes, 0 = leave on)", defaultValue: 10, range: "0..240"
        }
        section("Only when it's dark") {
            input "sunsetOffset", "number", title: "Minutes relative to sunset (negative = before)", defaultValue: -20, range: "-180..180"
            input "sunriseOffset", "number", title: "Minutes relative to sunrise (positive = after)", defaultValue: 20, range: "-180..180"
            input "onlyModes", "mode", title: "Only in these modes (optional)", multiple: true, required: false
        }
        section("Other") {
            label title: "Name this instance", required: false
            input "logEnable", "bool", title: "Debug logging", defaultValue: false
        }
    }
}

void installed() { initialize() }

void updated() {
    unsubscribe()
    unschedule()
    initialize()
}

void initialize() {
    atomicState.ownedOn = false
    if (people)   subscribe(people, "presence.present", "triggerHandler")
    if (doorLock) subscribe(doorLock, "lock.unlocked", "triggerHandler")
    subscribe(lights, "switch.off", "lightOffHandler")
    logDebug "initialized"
}

void triggerHandler(evt) {
    logDebug "trigger: ${evt.displayName} ${evt.value}"
    if (!isDark()) { logDebug "not dark - ignoring"; return }
    if (onlyModes && !(location.mode in onlyModes)) { logDebug "mode ${location.mode} not allowed"; return }

    boolean allOff = lights.every { it.currentValue("switch") != "on" }
    if (allOff) {
        log.info "${app.label}: ${evt.displayName} ${evt.value} after dark - turning on ${lights*.displayName.join(', ')}"
        lights*.on()
        atomicState.ownedOn = true
    } else if (!atomicState.ownedOn) {
        logDebug "lights already on (not by this app) - leaving them alone"
        return
    }
    // (re)start the off timer while this app owns the light
    int mins = (onMinutes ?: 0) as int
    if (mins > 0) runIn(mins * 60, "autoOff")
}

void autoOff() {
    if (atomicState.ownedOn) {
        log.info "${app.label}: timer done - turning lights off"
        atomicState.ownedOn = false
        lights*.off()
    }
}

// Someone (or something) turned the light off - we no longer own it
void lightOffHandler(evt) {
    if (atomicState.ownedOn) {
        logDebug "light turned off externally - cancelling timer"
        atomicState.ownedOn = false
        unschedule("autoOff")
    }
}

private boolean isDark() {
    def sun = getSunriseAndSunset(sunriseOffset: (sunriseOffset ?: 0) as int,
                                  sunsetOffset: (sunsetOffset ?: 0) as int)
    Date now = new Date()
    return now.after(sun.sunset) || now.before(sun.sunrise)
}

private void logDebug(String m) { if (logEnable) log.debug "${app.label}: ${m}" }
