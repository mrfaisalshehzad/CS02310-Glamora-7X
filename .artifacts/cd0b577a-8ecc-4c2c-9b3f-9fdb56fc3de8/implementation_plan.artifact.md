# Implementation Plan - Bottom Nav Icons & Search, Profile Cleanup, Top Action Bar & Multiple Service Selection

## User Review Required

> [!IMPORTANT]
> - **Bottom Navigation Icons**: Replacing text labels with clean icons (Home, Search, Bookings, Profile) across bottom nav bars.
> - **Search Functionality**: Wiring up search to allow filtering salons by name or category.
> - **Profile Cleanup**: Removing clutter items from profile and showing account data + logout.
> - **Top Action Bar**: Adding a top action bar across main screens with Favourites, Dark Theme toggle, and Settings icons.
> - **Multiple Service Selection**: Upgrading salon details so users can check/select multiple services and proceed with them.

## Proposed Changes

### 1. Bottom Navigation & Search
- Update bottom navigation XML layouts to use icons (`ic_home`, `ic_search`, `ic_bookings`, `ic_profile`).
- Wire up search functionality on `MainActivity` to filter salons.

### 2. Profile Screen Cleanup
- Simplify `activity_profile.xml` and `ProfileActivity.java` to display logged-in user account details and Logout.

### 3. Top Action Bar with Icons
- Create a reusable top bar / action bar with Favourites (heart), Dark Theme toggle, and Settings icon.
- Wire up icons to respective actions.

### 4. Multiple Service Selection
- Update `SalonDetailsActivity` and its layout to allow multi-selecting services (checkboxes or toggleable selection cards) and passing selected services and total price to booking/checkout.

### 5. Build & Clean Verification
- Ensure zero errors or warnings, and successful Gradle build.
