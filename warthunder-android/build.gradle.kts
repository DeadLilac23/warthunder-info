// 루트 빌드 파일: 모든 서브프로젝트/모듈에 공통 설정을 추가할 수 있다.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.kotlin.kapt) apply false
}
