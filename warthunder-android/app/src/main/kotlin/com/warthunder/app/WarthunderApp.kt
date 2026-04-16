package com.warthunder.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application 클래스.
 * @HiltAndroidApp 어노테이션이 Hilt 컴포넌트를 생성하여 앱 전역 의존성 주입을 활성화한다.
 */
@HiltAndroidApp
class WarthunderApp : Application()
