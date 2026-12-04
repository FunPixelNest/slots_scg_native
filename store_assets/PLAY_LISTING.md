# FunPixel Slots: Google Play listing and Play Console answers

Everything below is ready to paste into Play Console. Graphics are in this folder:
`icons/icon_777.png` (app icon 512x512), `feature_graphic.png` (1024x500), `phone/` and `tablet/` (8 screenshots each).

## Store listing

**App name** (30 max): `FunPixel Slots: Casino Games` (28)

**Short description** (80 max):
`Free slots with 23 slot machines, huge jackpots, free spins and daily bonuses!` (78)

**Full description** (4000 max):

```
Spin 23 colourful slot machines and chase HUGE JACKPOTS in FunPixel Slots, a free-to-play social casino game!

Sail with pirates, explore ancient Egypt, raid with Vikings, bake in a candy land, light up the neon city and much more. Every machine has its own symbols, music and bonus feature.

★ 23 UNIQUE SLOT MACHINES
Pirates, Egypt, Vikings, Candy, Neon Nights, Gems, Happy Farm, Witch's Cauldron, Wild West, Underwater, China, Greece, India and more. New machines unlock as you level up.

★ GRAND, MAJOR, MINOR & MINI JACKPOTS
Progressive jackpots grow with every spin. Will you be the one to land the GRAND?

★ 7 EXCITING BONUS FEATURES
• Hold & Spin: lock the coins and fill the board
• Free Spins with multipliers up to x10
• Cascading wins: symbols burst and new ones drop in
• Diamond Collection: fill the meter for a super bonus
• Coin Collector: grab every coin on the reels
• Bonus Wheel: spin for coins and jackpots
• Pick Bonus: open the treasure chests

★ FREE COINS EVERY DAY
Daily bonus with a 7-day streak, a daily lucky wheel, hourly bonus, piggy bank, tasks and missions.

★ LEVEL UP
Earn XP on every spin, unlock higher bets and new machines, and collect level-up rewards.

Play anytime. Big wins, mega wins and huge wins are waiting for you!

FunPixel Slots is intended for an adult audience (18+) for entertainment purposes only. It does not offer real-money gambling or an opportunity to win real money or prizes. Practice or success at social casino gaming does not imply future success at real-money gambling. Virtual coins have no real-world value and cannot be cashed out.

Privacy Policy: https://www.funpixelnest.com/funpixel-slots/privacy-policy.html
Terms of Service: https://www.funpixelnest.com/funpixel-slots/terms.html
```

**Category:** Game → Casino. **Tags:** Slots, Casino, Casual.
**Contact email:** support@funpixelnest.com. **Website:** https://www.funpixelnest.com
**Privacy policy URL:** https://www.funpixelnest.com/funpixel-slots/privacy-policy.html

## App content (Policy → App content)

| Form | Answer |
|---|---|
| Privacy policy | https://www.funpixelnest.com/funpixel-slots/privacy-policy.html |
| App access | All functionality is available without special access (no login) |
| Ads | Yes, the app contains ads |
| Content rating | See below |
| Target audience | 18 and over only. Not designed for children. |
| News app | No |
| Data safety | See below |
| Government app | No |
| Financial features | None |
| Health | None |
| Advertising ID | Yes: used for advertising and analytics (AdMob, Firebase) |
| Real-money gambling | No. It is a social casino game (simulated gambling) |

### Content rating questionnaire (IARC)
- Category: **Game**
- Violence, fear, sexuality, crude humour, language, drugs/alcohol/tobacco: **No**
  (Most Wanted shows a whiskey bottle as a slot symbol: answer "references to alcohol: Yes, mild" if the form asks about depictions.)
- **Simulated gambling: Yes.** Real-money gambling: **No**.
- Users can interact or exchange content: **No**. Shares location: **No**.
- In-app purchases of digital goods: **Yes**.
- Expected result: 18+ / Adults only in most regions because of simulated gambling.

### Data safety
Data is encrypted in transit: **Yes**. Users can request deletion: **Yes** (email support@funpixelnest.com).
Account creation: **No accounts**. Independent security review: No.

| Data type | Collected | Shared | Purpose | Optional? |
|---|---|---|---|---|
| Device or other IDs (advertising ID, Firebase installation ID) | Yes | Yes (ad partners) | Advertising, Analytics, Fraud prevention | Required |
| Approximate location (from IP, by ad SDKs) | Yes | Yes (ad partners) | Advertising | Required |
| App interactions (events such as level up, big win, ad watched) | Yes | No | Analytics | Required |
| Crash logs | Yes | No | App functionality, Analytics | Required |
| Diagnostics | Yes | No | App functionality, Analytics | Required |
| Purchase history | Yes (Google Play order id) | No | App functionality | Optional |

Not collected: name, email, contacts, precise location, photos, files, messages, health, financial info.

## In-app products (Monetize → Products → In-app products)
All are **consumable**. IDs must match exactly; the app shows the price Google Play returns.

| Product ID | Name | Description | Price (USD) |
|---|---|---|---|
| coins_1 | Coin Pack | Pack of virtual coins | 0.99 |
| coins_2 | Bag of Coins | Bag of virtual coins | 1.99 |
| coins_3 | Pile of Coins | Pile of virtual coins | 4.99 |
| coins_4 | Chest of Coins | Chest of virtual coins | 9.99 |
| coins_5 | Vault of Coins | Vault of virtual coins | 19.99 |
| coins_6 | Treasure of Coins | Treasure of virtual coins | 39.99 |
| welcome_offer | Welcome Offer | One-time bonus pack of virtual coins | 4.99 |
| piggy_bank | Piggy Bank | Break your piggy bank and collect its coins | 2.99 |

Coin amounts grow with the player's level (they scale with the minimum bet), so do not put coin numbers in the product names.

## Ads setup reminders
- AdMob: one app with 3 ad units (banner, interstitial, rewarded). Mediation groups for AppLovin, Unity, Mintegral, Liftoff.
- app-ads.txt is live at https://www.funpixelnest.com/app-ads.txt (Google publisher pub-5089346574611451, Unity, Liftoff, Mintegral lines).
  **Add the AppLovin line** from your AppLovin dashboard (Account → app-ads.txt) before release.
- The Play listing's developer website must be https://www.funpixelnest.com so ad networks can find app-ads.txt.
- Ad consent: the app uses Google's consent form. In AdMob → Privacy & messaging, create a **GDPR message** (and a
  **US states message**) for this app, or the form will not appear.
