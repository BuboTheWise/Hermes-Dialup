// Plugins are declared on the root buildscript classpath (not the `plugins {}`
// DSL) so that transitive dependencies of the plugin classloader can be forced.
//
// Why: Hilt 2.51's AggregatedRootIrValidator calls com.squareup.javapoet.
// ClassName.canonicalName(), which exists only in javapoet >= 1.12. AGP 8.5.2
// declares javapoet 1.10.0 in its POM, and on the merged plugin classloader
// the 1.10.0 jar wins the classpath ordering -> NoSuchMethodError in
// :app:hiltAggregateDepsDebug. Forcing 1.13.0 on this classpath fixes it.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.5.2")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.23")
        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin:1.9.23-1.0.20")
        classpath("com.google.dagger:hilt-android-gradle-plugin:2.51.1")
    }
    configurations.classpath {
        resolutionStrategy {
            force("com.squareup:javapoet:1.13.0")
        }
    }
}
