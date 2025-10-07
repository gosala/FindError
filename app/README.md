# FacePack Swap Magic

1. face-related features, including face swapping, video face swapping, AI portraits, and AI
   avatars.
2. This build includes several key updates and improvements to enhance user experience and
   engagement.

------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
The main copy of this project serves as the base from which we will segregate and release other features. from this copy builds will be separate.
------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

## this project features as follow :

1. **Face Packs**
2. **Face Swap**
3. **Face Video Swap**
4. **AI Portrait**
5. **AI Avatar**
6. **New UI Updated**
7. **Coin Flow**
8. **Face Pack Purchase**

`mediations`
9. **Facebook audiene network**
10. **Apploin**
11. **Pangle**

## change in project level due to increasing target version #34 we have chnge in project level
- classpath 'com.android.tools.build:gradle:7.4.2'

## Overview

1. The current build is being paused due to an eCPM Ads issue on the Console.
2. We are segregating the features into separate builds for individual releases to optimize
   performance and to get back eCPM state as before.

------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

### FROM V29 to V36 UPDATES

- **V29 Success Build**:

1. The V29 build, which included the (Only) Face Swap feature, achieved high eCPM.
2. After a month of stable release, a violation was detected in V29, leading to updates up to V34
   and a subsequent V35 update with a new UI.

- **V35 Update**:
- **Developer**: Rohith Desai
    - **Release Date**: 11/07/2024

1. Despite the new UI in V35, impressions have not matched those of V29 to V34. To address this.
2. We are segregating features and releasing each feature with regular updates.


- **V36 Update**:
- **Developer**: Rohith Desai
    - **Release Date**: 18/07/2024

    1. In Version V36, we fixed the V29 ad violation and Crop (Rotate) Exception and released the
       update.

------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

## Ongoing Update Plan

### V37.0 (1.2.0)

1. Only Face Swap and Face Packs options.
2. Remove all code related to AI Portraits, AI Avatars, and Coin Management.
3. Keep AI Portraits images in Face Swap as a new category.
4. Updated UI.

### V38.0 (1.2.1)

1. If Video Swap is implemented from the server side, add it as a separate option in the bottom
   navigation.

### V39.0 (1.2.2)

1. If AI Avatars is implemented from the server side without any issues, release an update with it.
2. Alternatively, implement Coin Management in this build based on V38.0 (1.2.1).

-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------

## Ongoing Update Plan

## Backlogs

1. Coins flow Dialy reward Dialog is not coming after day change.

### General Backlogs

1. Ensure the App Open feature is displayed correctly.
2. Set the following remote configurations on Firebase and integrate them into the selected project.

### Remote Config Backlogs

1. Enable/disable bottom menu via Firebase key.
2. Enable/disable the AI Portrait tab in the bottom menu.
3. Enable/disable the AI Face Pack tab in the bottom menu.
4. Enable/disable the AI Avatar tab in the bottom menu.
5. Introduce a separate integer key for FCM delay to navigate to the result screen.
6. Create a new key to enable/disable the Coin Flow feature.
7. Enable/disable the App Open feature on the Get Started s    creen.
8. Enable/disable the App Open feature on the Home screen.

## Installation

Follow these steps to set up the project:

1. **Clone the Repository:**
    ```sh 
    git clone https://github.com/Samarasa/faceswap-magic
    ```

2. **Open the Project in Android Studio:**
    - Launch Android Studio.
    - Click on `Open an existing Android Studio project`.
    - Navigate to the cloned project directory and select it.

3. **Build the Project:**
    - Allow Android Studio to download the necessary dependencies.
    - Once the download is complete, click on the `Build` menu and select `Rebuild Project`.

-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------

 