# Play Store Preparation Checklist

## 1. Release Goal
Prepare the Android MVP for Google Play internal testing first, then staged public release.

## 2. Required Technical Items
- Successful Android Studio Gradle sync
- Debug build runs on device or emulator
- Release signing key created
- Versioning policy defined
- App icon assets added
- Privacy policy URL prepared
- Crash test and permission flow test completed

## 3. Google Play Console Setup
- Create app in Play Console
- Default language: English or Korean
- App name: `K-Translate Camera`
- Category: `Travel` or `Tools`
- Contact email
- Privacy policy URL

## 4. Store Listing Assets
- App name
- Short description
- Full description
- App icon 512x512
- Feature graphic 1024x500
- Phone screenshots
- Optional promo graphic / website link

## 5. Policy and Form Requirements
- Data safety form
- App content questionnaire
- Target audience and content rating
- Camera permission disclosure
- If translation models download over network, disclose network usage clearly

## 6. Test Plan Before Internal Release
- Permission denied flow
- First model download flow
- Offline behavior after models are installed
- No Korean text detected case
- Repeated text stability
- Language switching among EN / JP / CN
- Low-light and angled menu test

## 7. Release Assets To Prepare Next
- `privacy-policy.html`
- `store-listing.md`
- `release-checklist.md`
- Screenshot capture list
