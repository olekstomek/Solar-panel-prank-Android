# Solar-panel-prank-Android
An Android application that reacts to light levels and simulates battery charging

[App available in Huawei AppGallery](https://appgallery.huawei.com/#/app/C103659141)

Check video:

[![Solar panel prank Android](https://img.youtube.com/vi/qHGJpQYYuLQ/0.jpg)](https://www.youtube.com/watch?v=qHGJpQYYuLQ "Solar panel prank Android")

It is a simple application written for fun and for a joke. The application simulates the charging of the phone battery depending on the light intensity. If there is too little lighting, you see a message that the quality is low. If there is enough light intensity you will see battery charging animations (animation will be slow or fast depending on Lux (lx)).

You can change the graphics of the solar panel - it does not affect the behavior of the battery charging animation.

The application can manage the brightness of your smartphone screen, but you can also turn it off. The brightness adjustment is based on the fact that the brighter the surroundings, the brighter your smartphone screen will be. The darker the environment, the darker your smartphone screen will be. The brightness is changed only while the app is open, so your system brightness settings stay as they were.

You can also set the option that the screen does not turn off automatically while the app is open.

## Building

Requires JDK 17 or newer (CI uses JDK 21). The app supports Android 8.0 (API 26) and newer.

```sh
./gradlew build
```

![pjimage](https://user-images.githubusercontent.com/26818304/104095461-305ef180-5297-11eb-9e46-cf1815060763.jpg)
