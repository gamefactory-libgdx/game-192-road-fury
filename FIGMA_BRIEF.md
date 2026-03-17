# Road Fury — Figma AI Design Brief

---

## 1. Art Style & Color Palette

**Art Style:** Flat, bold cartoon aesthetic with vibrant, saturated colors and minimal gradients. Geometric shapes and smooth curves define all UI elements and game assets. The style prioritizes clarity and readability on small mobile screens while maintaining energetic, arcade-game personality. All icons and illustrations use consistent stroke weight (2–3px) and avoid complex details that would muddy at 480px width.

**Primary Color Palette:**
- **#FF6B35** (Vibrant Orange) — Primary action buttons, highlights, danger/collision states
- **#004E89** (Deep Blue) — Headers, primary text, navigation backgrounds
- **#1ABC9C** (Teal) — Coins, collectibles, secondary actions, success states
- **#2D2D2D** (Near-Black Charcoal) — Road surfaces, primary text on light backgrounds

**Accent Colors:**
- **#FFD93D** (Golden Yellow) — Warnings, speed indicators, premium/rare items in Garage
- **#E74C3C** (Bright Red) — Crash feedback, obstacles, game-over emphasis

**Typography Mood:** Bold, sans-serif, high-contrast. Primary font: geometric sans (e.g., Rubik, Inter Bold, or Poppins Bold). Headers use weight 700–800; body text uses weight 600. All text is left-aligned or center-aligned for clarity. Minimum size 14px for body, 20px for headers.

---

## 2. App Icon — icon_512.png (512×512px)

**Background:** Linear gradient from **#004E89** (top-left) to **#1ABC9C** (bottom-right), creating a sense of forward motion and energy.

**Central Symbol:** A stylized top-down car viewed from above, centered and occupying ~280px of the canvas. The car body is **#FF6B35** (orange) with a darker **#2D2D2D** accent stripe down the center. Two white circular headlights (front) and one teal circular taillight (rear) provide depth. A subtle **#FFD93D** (golden) glow radiates 12px around the car, suggesting speed and energy.

**Glow & Shadow Effects:** A soft outer glow (blur: 24px, opacity: 60%, color: **#FFD93D**) creates a halo effect around the car. A subtle inner shadow (inset, blur: 8px, color: **#2D2D2D**, opacity: 20%) on the car body adds dimensionality. The road beneath the car is a thin **#2D2D2D** stripe with three lane dividers in **#1ABC9C**, reinforcing the top-down mechanic.

**Overall Mood:** Dynamic, arcade-inspired, immediately communicates high-speed racing. The gradient and glow create energy without being cluttered. Safe zone (main artwork) stays within central 400×400px area.

---

## 3. UI Screens (480×854 portrait)

### MainMenuScreen
**Background:** Full-screen vertical gradient from **#004E89** (top) to **#1ABC9C** (bottom). A subtle repeating road-lane texture (white dashed lines, opacity: 15%) fills the background to reinforce the racing theme.

**Header:** "ROAD FURY" title text in **#FF6B35**, positioned top-center (y: 60px), font size 48px, weight 800. A small decorative car icon sits above the title (centered, 32×32px, **#FFD93D**).

**Buttons:** Five primary action buttons, stacked vertically, center-aligned, spanning x: 60 to x: 420 (300px wide):
- **"PLAY"** button — **#FF6B35** background, **#FFFFFF** text, 56px height, positioned y: 320px
- **"GARAGE"** button — **#1ABC9C** background, **#FFFFFF** text, 56px height, positioned y: 400px
- **"LEADERBOARD"** button — **#004E89** background with **#FF6B35** border (3px), **#FFFFFF** text, 56px height, positioned y: 480px
- **"SETTINGS"** button — **#2D2D2D** background, **#FFFFFF** text, 48px height, positioned y: 560px
- **"CREDITS"** button — **#2D2D2D** background, **#FFFFFF** text, 48px height, positioned y: 625px

**HUD Elements:** Coin balance displayed top-right corner (x: 380, y: 20) in teal **#1ABC9C** text, preceded by a small coin icon (24×24px). Best score displayed in small **#FFD93D** text below coin count.

---

### LocationSelectScreen
**Background:** Identical gradient to MainMenuScreen (**#004E89** to **#1ABC9C**).

**Header:** "SELECT LOCATION" title in **#FF6B35**, top-center (y: 50px), font size 36px, weight 700.

**Location Cards:** Three horizontal cards (each ~140×200px), arranged in a column, center-aligned (y: 150, 340, 530px). Each card has a **#2D2D2D** semi-transparent background (opacity: 85%) with a 3px **#FF6B35** border. Card contents:
  - **Desert Card (top):** "DESERT HIGHWAY" in **#FFD93D** (20px), golden sand texture background (40% opacity), difficulty indicator "⭐⭐ Medium" in **#FFFFFF** below title
  - **Jungle Card (middle):** "JUNGLE ROAD" in **#1ABC9C** (20px), green vegetation texture background, difficulty indicator "⭐⭐⭐ Hard" in **#FFFFFF**
  - **Arctic Card (bottom):** "ARCTIC FREEWAY" in **#FFFFFF** (20px), icy blue texture background, difficulty indicator "⭐ Easy" in **#FFFFFF**

**Buttons:** "PLAY" button (56px height, **#FF6B35** background) positioned below each location card (bottom of each card area), with text centered in white.

**Back Button:** Small back arrow icon top-left (x: 20, y: 20), **#FFFFFF**, tappable area 48×48px.

---

### DesertGameScreen
**Background:** Full-screen desert road view. Road occupies center 240px width, rendered as a **#8B7355** (tan dirt) rectangle with three black lane dividers (width: 3px each). Distant horizon in **#FFD93D** gradient at top; endless repeating road tiles scrolling downward.

**HUD Overlay (top-left corner):**
- **Score** label "Score: 1245" in **#FFFFFF**, font size 18px, positioned x: 20, y: 20
- **Coin Count** displaying "💰 387" in **#1ABC9C**, font size 18px, positioned x: 20, y: 50
- **Speed Indicator** (vertical bar, **#FF6B35** fill) positioned x: 20, y: 85, height 60px, animates with game speed

**Car Model:** Player's car (fixed bottom-center, y: 780px, x: 216–264px) is **#FF6B35** (orange) with **#2D2D2D** details, 48×32px. A thin teal taillight accent at rear.

**Game Elements:** Oncoming enemy vehicles render as small rectangles (various colors: **#E74C3C** red, **#004E89** blue) scrolling downward in lanes. Coins render as small teal circles (16×16px, **#1ABC9C**) with subtle golden glow. Obstacles (debris, rocks) render as **#2D2D2D** irregular shapes.

**No UI Buttons During Play:** Swipe zones are invisible; swiping left/right anywhere in the gameplay area changes lanes. A subtle "TAP TO PAUSE" label in small **#FFFFFF** text (opacity: 50%) centered at y: 40px alerts new players.

---

### JungleGameScreen
**Background:** Full-screen jungle road view. Road occupies center 240px width, rendered as a **#2D5016** (dark forest green) with three bright teal lane dividers (**#1ABC9C**). Dense vegetation (semi-transparent green textures) flanks left and right edges. Scrolling jungle foliage creates depth.

**HUD Overlay (top-left corner):** Identical layout to DesertGameScreen:
- **Score** in **#FFFFFF**
- **Coin Count** in **#1ABC9C**
- **Speed Indicator** bar in **#FF6B35**

**Car Model:** Same player car (**#FF6B35**, 48×32px, fixed bottom-center).

**Game Elements:** Jungle-specific obstacles (fallen logs, **#8B4513** brown shapes; vines, thin **#2D5016** lines; wild animals, rounded **#E74C3C** shapes). Coins identical to Desert variant. Enemy vehicles are **#004E89** and **#2D2D2D** colored to blend with jungle theme.

**Pause Hint:** "TAP TO PAUSE" label identical to Desert variant.

---

### ArcticGameScreen
**Background:** Full-screen arctic freeway view. Road occupies center 240px width, rendered as **#E8F4F8** (pale icy blue) with three darker blue lane dividers (**#004E89**, width: 3px). Snowy, icy texture fills the road surface (white speckles, opacity: 30%). Distant ice mountains in light blue gradient at top.

**HUD Overlay (top-left corner):** Identical layout to Desert and Jungle variants:
- **Score** in **#FFFFFF**
- **Coin Count** in **#1ABC9C**
- **Speed Indicator** bar in **#FF6B35**

**Car Model:** Player car same as other variants (**#FF6B35**, 48×32px).

**Game Elements:** Arctic-specific obstacles (ice blocks, **#B0E0E6** pale blue shapes; snow drifts, **#FFFFFF** mounds; frozen debris, **#E8F4F8** fragments). Coins identical. Enemy vehicles rendered in **#004E89** and white to suggest icy theme.

**Pause Hint:** "TAP TO PAUSE" label.

---

### GameOverScreen
**Background:** Semi-transparent dark overlay (**#2D2D2D**, opacity: 85%) covering entire screen, with a 400×500px white card centered (x: 40, y: 177). Card has 12px rounded corners and a **#FF6B35** border (4px).

**Header:** "GAME OVER" in large **#E74C3C** (36px, weight 800), centered at top of card (y: 30px, relative to card top).

**Stats Section** (card interior, starting y: 90px relative to card):
- **"Final Score: 5,420"** in **#004E89**, 20px, weight 700
- **"Coins Earned: 487"** in **#1ABC9C**, 18px, weight 600
- **"Best Streak: 23 vehicles dodged"** in **#2D2D2D**, 16px, weight 500
- **"Personal Best: 12,840"** in **#FFD93D**, 18px, weight 700

**Action Buttons** (bottom of card, y: 420px relative to card top):
- **"PLAY AGAIN"** button — **#FF6B35** background, **#FFFFFF** text, 56px height, positioned center-bottom of card, width 200px
- **"BACK TO MENU"** button — **#004E89** background, **#FFFFFF** text, 48px height, positioned below "PLAY AGAIN", width 200px

**Visual Flourish:** Confetti-like particles (small **#FFD93D** and **#FF6B35** circles, opacity: 60%) animate subtly around the card for 2–3 seconds, then fade.

---

### GarageScreen
**Background:** Full-screen vertical gradient from **#004E89** (top) to **#1ABC9C** (bottom). A subtle grid pattern (opacity: 10%, **#2D2D2D**) overlays the background.

**Header:** "GARAGE" title in **#FF6B35**, top-center (y: 30px), font size 40px, weight 800. Directly below: **"Coins: 1,247"** in **#1ABC9C**, 18px, weight 600.

**Car Skin Grid:** A scrollable vertical list of car skins, each rendered as a 150×180px card with:
- Car preview image (120×80px, centered in card, showing the top-down car model in different colors)
- Skin name below preview (e.g., "Classic Orange", "Golden Lightning") in **#FFFFFF**, 14px, weight 600
- Price label in bottom-right corner (e.g., "500 💰") in **#FFD93D**, 12px, OR a "✓ Owned" checkmark in **#1ABC9C** if already purchased
- Card background: **#2D2D2D** with **#FF6B35** border (2px) if locked, **#1ABC9C** border if owned/selected
- Three cards visible per screen; scroll reveals more below

**Sample Skins:** 
  - "Classic Orange" (default, **#FF6B35**) — Owned checkmark
  - "Midnight Blue" (**#004E89**) — 500 coins
  - "Golden Lightning" (**#FFD93D**) — 750 coins
  - "Emerald Racer" (**#1ABC9C**) — 600 coins
  - "Crimson Fury" (**#E74C3C**) — 800 coins

**Back Button:** Top-left back arrow (48×48px, **#FFFFFF**, x: 20, y: 20).

---

### LeaderboardScreen
**Background:** Full-screen vertical gradient from **#004E89** (top) to **#1ABC9C** (bottom). Subtle stars (opacity: 15%, **#FFD93D**) sprinkle across background.

**Header:** "LEADERBOARD" title in **#FF6B35**, top-center (y: 30px), font size 38px, weight 800. Below: **"Your Rank: #47 | Best Score: 12,840"** in **#FFFFFF**, 14px, weight 500.

**Leaderboard List:** Vertical scrollable table (starting y: 120px, ending y: 800px), displaying Top 10 ranks:

Each rank row spans full width (x: 20 to x: 460) and occupies 60px height:
- **Rank Number** (e.g., "#1", "#2") — **#FFD93D** text, 18px, weight 700, left-aligned (x: 30px)
- **Player Name** (e.g., "SpeedKing92") — **#FFFFFF** text, 16px, weight 600, left-aligned (x: 70px)
- **Score** (e.g., "45,670") — **#1ABC9C** text, 16px, weight 700, right-aligned (x: 380px)

Row background alternates: every odd row has a **#2D2D2D** tint (opacity: 20%); even rows are transparent.

**Highlighted Row (Player's Rank):** If player rank is in Top 10, that row gets a **#FF6B35** left border (6px width) and slightly brighter text.

**Back Button:** Top-left back arrow (48×48px, **#FFFFFF**, x: 20, y: 20).

---

### SettingsScreen
**Background:** Full-screen vertical gradient from **#004E89** (top) to **#1ABC9C** (bottom).

**Header:** "SETTINGS" title in **#FF6B35**, top-center (y: 30px), font size 40px, weight 800.

**Settings Options** (starting y: 110px, each section spans x: 30 to x: 450):

1. **Audio Section** (y: 110px):
   - **"Master Volume"** label in **#FFFFFF**, 16px, weight 600
   - Slider control (visual: horizontal bar, **#2D2D2D** background, **#FF6B35** fill, 300px wide, height 6px)
   - Percentage text right-aligned (e.g., "80%") in **#FFD93D**

2. **SFX Section** (y: 180px):
   - **"SFX Volume"** label in **#FFFFFF**, 16px, weight 600
   - Slider identical to audio slider
   - Toggle switch right-aligned (visual: rounded pill, **#004E89** background when off, **#1ABC9C** when on, 56×32px)

3. **Difficulty Preset** (y: 250px):
   - **"Difficulty"** label in **#FFFFFF**, 16px, weight 600
   - Three radio-button options below:
     - ⭕ **"Easy"** (**#1ABC9C** text, 14px) — selected dot in **#FF6B35**
     - ⭕ **"Normal"** (**#FFFFFF** text, 14px)
     - ⭕ **"Hard"** (**#FFFFFF** text, 14px)

4. **Language Selection** (y: 350px):
   - **"Language"** label in **#FFFFFF**, 16px, weight 600
   - Dropdown menu (visual: **#2D2D2D** box, **#FF6B35** border, 2px, showing current language "English")

5. **Danger Zone** (y: 450px):
   - **"Reset Game Data"** button — **#E74C3C** background, **#FFFFFF** text, 56px height, width 300px, centered
   - Small warning text below in **#FFD93D** (12px): "This action cannot be undone"

**Back Button:** Top-left back arrow (48×48px, **#FFFFFF**, x: 20, y: 20).

---

## 4. Export Checklist

- icon_512.png (512×512)
- ui/mainmenu_screen.png (480×854)
- ui/locationselect_screen.png (480×854)
- ui/game_desert.png (480×854)
- ui/game_jungle.png (480×854)
- ui/game_arctic.png (480×854)
- ui/gameover_screen.png (480×854)
- ui/garage_screen.png (480×854)
- ui/leaderboard_screen.png (480×854)
- ui/settings_screen.png (480×854)

**Total: 10 files**
