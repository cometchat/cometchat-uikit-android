package com.cometchat.uikit.lint

import com.android.tools.lint.checks.infrastructure.TestFiles.kotlin
import com.android.tools.lint.checks.infrastructure.TestFiles.xml
import com.android.tools.lint.checks.infrastructure.TestLintTask
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import org.junit.Test

/**
 * ENG-41259 / F6: the left/right guard flags what would not mirror and lets symmetric and
 * window-inset code through.
 */
class RtlPhysicalLayoutDetectorTest {

    /**
     * No SDK and no android.jar: the detector matches constants and properties by source text
     * and methods by name, so the Kotlin samples stub what they call in their own package.
     */
    private fun lintTask(): TestLintTask =
        lint().issues(RtlPhysicalLayoutDetector.ISSUE).allowMissingSdk().allowCompilationErrors()

    // ── layout XML ──────────────────────────────────────────────────────────

    @Test
    fun `physical padding, margin, relative and drawable attributes are flagged`() {
        lintTask().files(
            xml(
                "res/layout/sample.xml",
                """
                <RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:paddingLeft="8dp">
                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginRight="4dp"
                        android:layout_alignParentRight="true"
                        android:drawableLeft="@android:drawable/ic_menu_add" />
                </RelativeLayout>
                """
            ).indented()
        ).run().expectErrorCount(4)
    }

    @Test
    fun `gravity values containing left or right are flagged, start and end are not`() {
        lintTask().files(
            xml(
                "res/layout/sample.xml",
                """
                <LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:gravity="center_vertical|right">
                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_gravity="bottom|end"
                        android:gravity="start" />
                </LinearLayout>
                """
            ).indented()
        ).run().expectErrorCount(1)
    }

    @Test
    fun `a symmetric left and right pair is allowed`() {
        lintTask().files(
            xml(
                "res/layout/sample.xml",
                """
                <FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:paddingLeft="12dp"
                    android:paddingRight="12dp">
                    <View
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginLeft="@dimen/cometchat_margin_2"
                        android:layout_marginRight="@dimen/cometchat_margin_2" />
                </FrameLayout>
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun `an asymmetric pair is flagged on both sides`() {
        lintTask().files(
            xml(
                "res/layout/sample.xml",
                """
                <FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:paddingLeft="12dp"
                    android:paddingRight="0dp" />
                """
            ).indented()
        ).run().expectErrorCount(2)
    }

    @Test
    fun `constraint layout left and right anchors are flagged under the app namespace`() {
        lintTask().files(
            xml(
                "res/layout/sample.xml",
                """
                <androidx.constraintlayout.widget.ConstraintLayout
                    xmlns:android="http://schemas.android.com/apk/res/android"
                    xmlns:app="http://schemas.android.com/apk/res-auto"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent">
                    <View
                        android:id="@+id/a"
                        android:layout_width="0dp"
                        android:layout_height="0dp"
                        app:layout_constraintLeft_toLeftOf="parent"
                        app:layout_constraintEnd_toEndOf="parent" />
                </androidx.constraintlayout.widget.ConstraintLayout>
                """
            ).indented()
        ).run().expectErrorCount(1)
    }

    @Test
    fun `logical attributes are clean`() {
        lintTask().files(
            xml(
                "res/layout/sample.xml",
                """
                <RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:paddingStart="8dp"
                    android:paddingEnd="8dp">
                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="4dp"
                        android:layout_alignParentEnd="true"
                        android:drawableStart="@android:drawable/ic_menu_add"
                        android:gravity="center_vertical|start" />
                </RelativeLayout>
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun `drawable resources are out of scope`() {
        lintTask().files(
            xml(
                "res/drawable/sample.xml",
                """
                <layer-list xmlns:android="http://schemas.android.com/apk/res/android">
                    <item android:left="4dp" android:drawable="@android:color/black" />
                </layer-list>
                """
            ).indented()
        ).run().expectClean()
    }

    // ── Kotlin ──────────────────────────────────────────────────────────────

    @Test
    fun `Gravity LEFT and RIGHT and RelativeLayout left and right rules are flagged`() {
        lintTask().files(
            kotlin(
                """
                package test
                import android.view.Gravity
                import android.widget.RelativeLayout
                fun f(params: RelativeLayout.LayoutParams): Int {
                    params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT)
                    val g = Gravity.LEFT or Gravity.CENTER_VERTICAL
                    val ok = Gravity.START or Gravity.END
                    return g + ok
                }
                """
            ).indented()
        ).run().expectErrorCount(2)
    }

    @Test
    fun `leftMargin and rightMargin assignments are flagged`() {
        lintTask().files(
            kotlin(
                """
                package test
                class Params {
                    var leftMargin = 0; var rightMargin = 0; var topMargin = 0; var marginStart = 0
                }
                fun f(params: Params, margin: Int) {
                    params.leftMargin = margin
                    params.rightMargin = 0
                    params.marginStart = margin
                    params.topMargin = params.leftMargin
                }
                """
            ).indented()
        ).run().expectErrorCount(2)
    }

    @Test
    fun `asymmetric setPadding and setMargins are flagged, symmetric and inset ones are not`() {
        lintTask().files(
            kotlin(
                """
                package test
                class Insets(val left: Int, val top: Int, val right: Int, val bottom: Int)
                class Box {
                    fun setPadding(left: Int, top: Int, right: Int, bottom: Int) {}
                    fun setMargins(left: Int, top: Int, right: Int, bottom: Int) {}
                }
                fun f(v: Box, params: Box, p: Int, systemBars: Insets) {
                    v.setPadding(p, 0, p, 0)
                    v.setPadding(0, 0, 0, 0)
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                    v.setPadding(p, 0, 0, 0)
                    params.setMargins(p / 2, p / 2, p / 2, p / 2)
                    params.setMargins(p, 0, 0, p)
                }
                """
            ).indented()
        ).run().expectErrorCount(2)
    }

    @Test
    fun `a super pass-through and a call that keeps the current horizontal padding are allowed`() {
        lintTask().files(
            kotlin(
                """
                package test
                open class Box {
                    var paddingLeft = 0; var paddingRight = 0
                    open fun setPadding(left: Int, top: Int, right: Int, bottom: Int) {}
                    fun setPaddingRelative(start: Int, top: Int, end: Int, bottom: Int) {}
                }
                class Date : Box() {
                    override fun setPadding(left: Int, top: Int, right: Int, bottom: Int) {
                        super.setPadding(left, top, right, bottom)
                        setPaddingRelative(left, top, right, bottom)
                    }
                }
                fun f(v: Box, top: Int, bottom: Int) {
                    v.setPadding(v.paddingLeft, top, v.paddingRight, bottom)
                }
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun `Compose absolute alignment, text align and padding are flagged`() {
        lintTask().files(
            kotlin(
                """
                package androidx.compose.ui
                object AbsoluteAlignment { val Left = 0; val TopRight = 1 }
                object Alignment { val Start = 0 }
                """
            ).indented(),
            kotlin(
                """
                package androidx.compose.ui.text.style
                object TextAlign { val Left = 0; val Right = 1; val Start = 2; val End = 3 }
                """
            ).indented(),
            kotlin(
                """
                package androidx.compose.foundation.layout
                import androidx.compose.ui.Modifier
                fun Modifier.absolutePadding(left: Int = 0, top: Int = 0, right: Int = 0, bottom: Int = 0): Modifier = this
                fun Modifier.padding(start: Int = 0): Modifier = this
                """
            ).indented(),
            kotlin(
                """
                package androidx.compose.ui
                interface Modifier { companion object : Modifier }
                """
            ).indented(),
            kotlin(
                """
                package test
                import androidx.compose.foundation.layout.absolutePadding
                import androidx.compose.foundation.layout.padding
                import androidx.compose.ui.AbsoluteAlignment
                import androidx.compose.ui.Alignment
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.text.style.TextAlign
                fun f() {
                    val a = AbsoluteAlignment.Left
                    val b = TextAlign.Right
                    val c = Modifier.absolutePadding(left = 4)
                    val okA = Alignment.Start
                    val okB = TextAlign.Start
                    val okC = Modifier.padding(start = 4)
                }
                """
            ).indented()
        ).run().expectErrorCount(3)
    }
}
