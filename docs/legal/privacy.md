# Pulse Metronome — Privacy Policy

**Effective date:** 2026-12-22

Pulse Metronome is a free, open-source pacing aid for meditation and relaxation. This policy explains what the app does with information. In short: **the app does not send anything you do in it to the developer or to anyone else.**

## Information the app handles

- **Pulse readings** while a session runs, from whichever pulse source you choose:
  - a pulse oximeter, over Bluetooth;
  - a watch that shares heart rate over Bluetooth (for example a Fitbit or Pixel Watch with heart-rate sharing turned on);
  - the Pulse Metronome app on a Wear OS watch;
  - a Fitbit watch running the HR Service app, through the Fitbit app on your phone.
- **Session history:** dates, durations, target and metronome BPM, and pulse readings sampled during each session.
- **Settings:** your Setup and Settings choices, which pulse source you use, and the Bluetooth addresses (with their type) of previous devices you have connected to, so the app can find them again.

All of this is stored **only on your phone**, in the app's private storage.

## Watches

- **Wear OS watch:** the watch app reads your heart rate from the watch's sensor only while a session you started on the phone is running. It uses the watch's Health Services, which may count the session as a workout. Readings and session status go from the watch to your phone over the watch's existing connection to the phone (Google Play services on both devices). They are not sent anywhere else.
- **Bluetooth heart-rate sharing:** when you turn on heart-rate sharing on your watch, the phone app connects to it like any Bluetooth heart-rate monitor. The watch may ask you to confirm or pair. The app only receives your heart rate.
- **Fitbit app:** the HR Service app on your Fitbit watch sends your heart rate to the Fitbit app on your phone, which passes it to Pulse Metronome over a connection inside your phone (localhost). That connection cannot reach other devices or the internet. How the Fitbit app itself handles your data is covered by Fitbit's and Google's privacy policies.

## Information the app does not collect or share

- The app has **no account**, **no ads**, **no analytics** and **no tracking**.
- The app **does not send any information off of the phone.** Its only use of the internet permission is to facilitate the connection inside your phone described above for the Fitbit app.
- The app does not sell, rent or share information with third parties.

## Device backups

Android's own device backup may include the app's stored data in your Google account backup. That backup is operated by Android and Google, not by this app. For details about how device backups are stored and used, check with Google, your phone's manufacturer or your carrier.

## Permissions

- **Bluetooth (nearby devices):** to find and connect to your pulse oximeter or a watch that shares heart rate.
- **Notifications:** to show the running session and the end-of-session alarm.
- **Internet:** only to receive heart rate from the Fitbit app on the same phone (see Watches). Nothing is sent over the internet.
- **Heart rate / body sensors (Wear OS watch app):** to read your heart rate during a session.

Android requires these permissions before any app can use these features. They are not used for anything else.

## Deleting your data

Uninstalling the app from your phone (and watch) deletes all of its data from those devices. (Copies in a device backup are managed by Android/Google.)

## Not a medical device

Pulse Metronome is not a medical device and is not intended to diagnose, treat, prevent or monitor any medical condition. See the FAQ for more.

## Children

The app is not directed at children and does not knowingly collect information from anyone.

## Changes to this policy

If this policy changes, the updated version will be published at this address and in the app, with a new effective date.

## Contact

Questions about this policy: open an issue on GitHub: [github.com/shanec42/pulse-metronome/issues](https://github.com/shanec42/pulse-metronome/issues).
