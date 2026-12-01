package com.cometchat.uikit.lint

import com.android.SdkConstants.ANDROID_URI
import com.android.SdkConstants.AUTO_URI
import com.android.tools.lint.client.api.UElementHandler
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.ResourceXmlDetector
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import com.android.tools.lint.detector.api.XmlContext
import com.android.resources.ResourceFolderType
import com.intellij.psi.PsiMember
import com.intellij.psi.PsiMethod
import org.jetbrains.uast.UBinaryExpression
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UElement
import org.jetbrains.uast.UExpression
import org.jetbrains.uast.UQualifiedReferenceExpression
import org.jetbrains.uast.USimpleNameReferenceExpression
import org.jetbrains.uast.UastBinaryOperator
import org.jetbrains.uast.getParentOfType
import org.w3c.dom.Attr
import org.w3c.dom.Element
import java.util.EnumSet

/**
 * Flags left/right layout code in library sources where start/end belongs (ENG-41259,
 * Full RTL Support task F6 / ENG-41247). A physical side does not move when the kit's
 * direction is right-to-left, so every such attribute is a regression waiting for the
 * next RTL pass.
 *
 * Layout XML: `paddingLeft/Right`, `layout_marginLeft/Right`, `layout_alignParentLeft/Right`,
 * `layout_toLeftOf/toRightOf`, `layout_alignLeft/Right`, `drawableLeft/Right`,
 * the `layout_constraintLeft_…` and `layout_constraintRight_…` anchors, `layout_goneMarginLeft/Right`, and `gravity`,
 * `layout_gravity`, `foregroundGravity` values containing `left` or `right`.
 *
 * Kotlin/Java: `Gravity.LEFT/RIGHT`, `RelativeLayout.ALIGN_PARENT_LEFT/RIGHT`, `LEFT_OF`,
 * `RIGHT_OF`, `ALIGN_LEFT/RIGHT`, assignments to `leftMargin`/`rightMargin`, asymmetric
 * `setPadding(l, t, r, b)` / `setMargins(l, t, r, b)`, and the Compose absolutes
 * `Modifier.absolutePadding`, `Modifier.absoluteOffset`, `AbsoluteAlignment.*` and
 * `TextAlign.Left/Right`.
 *
 * Allowed on purpose: a symmetric pair (the same value on both sides, e.g.
 * `setPadding(p, 0, p, 0)` or `paddingLeft="8dp"` with `paddingRight="8dp"`), and window-inset
 * padding (`systemBars.left`, `insets.right`, ...), which really is about the screen's sides.
 * Anything else that must stay physical — a media player row that is LTR in every direction —
 * is a `layoutDirection` decision, not a left/right attribute, and needs no suppression.
 */
class RtlPhysicalLayoutDetector : ResourceXmlDetector(), SourceCodeScanner {

    // ── layout XML ──────────────────────────────────────────────────────────

    override fun appliesTo(folderType: ResourceFolderType): Boolean =
        folderType == ResourceFolderType.LAYOUT

    override fun getApplicableAttributes(): Collection<String> =
        PHYSICAL_ATTRIBUTES.keys + GRAVITY_ATTRIBUTES

    override fun visitAttribute(context: XmlContext, attribute: Attr) {
        if (attribute.namespaceURI != ANDROID_URI && attribute.namespaceURI != AUTO_URI) return
        val name = attribute.localName ?: return

        if (name in GRAVITY_ATTRIBUTES) {
            val flags = attribute.value.split('|').map { it.trim() }
            val physical = flags.filter { it == "left" || it == "right" }
            if (physical.isNotEmpty()) {
                report(
                    context, attribute,
                    "`$name=\"${attribute.value}\"` uses a physical side; use " +
                        "`${physical.joinToString("|") { if (it == "left") "start" else "end" }}` " +
                        "so it mirrors in RTL"
                )
            }
            return
        }

        val logical = PHYSICAL_ATTRIBUTES[name] ?: return
        if (isSymmetricPair(attribute.ownerElement, name, attribute.namespaceURI)) return
        report(context, attribute, "`$name` is a physical side; use `$logical` so it mirrors in RTL")
    }

    private fun report(context: XmlContext, attribute: Attr, message: String) {
        context.report(ISSUE, attribute, context.getLocation(attribute), "$message (ENG-41259).")
    }

    /** `paddingLeft="8dp"` next to `paddingRight="8dp"` is symmetric and cannot mis-render. */
    private fun isSymmetricPair(element: Element, name: String, namespace: String?): Boolean {
        val twin = SYMMETRIC_TWIN[name] ?: return false
        val other = element.getAttributeNodeNS(namespace, twin) ?: return false
        return other.value == element.getAttributeNodeNS(namespace, name)?.value
    }

    // ── Kotlin / Java ───────────────────────────────────────────────────────

    override fun getApplicableUastTypes(): List<Class<out UElement>> =
        listOf(UQualifiedReferenceExpression::class.java, UBinaryExpression::class.java)

    override fun createUastHandler(context: JavaContext): UElementHandler = object : UElementHandler() {

        /**
         * `Gravity.LEFT`, `AbsoluteAlignment.TopRight`, `TextAlign.Left`, ... Resolved first, so an
         * import alias cannot hide the type; the source text is the fallback when nothing resolves.
         */
        override fun visitQualifiedReferenceExpression(node: UQualifiedReferenceExpression) {
            val key = resolvedConstantKey(node) ?: textualConstantKey(node) ?: return
            val logical = PHYSICAL_CONSTANTS[key] ?: return
            context.report(
                ISSUE, node, context.getLocation(node),
                "`$key` is a physical side; use `$logical` so it mirrors in RTL (ENG-41259)."
            )
        }

        private fun resolvedConstantKey(node: UQualifiedReferenceExpression): String? {
            val member = node.resolve() as? PsiMember ?: return null
            val owner = member.containingClass?.qualifiedName?.removeSuffix(".Companion") ?: return null
            if (owner !in PHYSICAL_CONSTANT_OWNERS) return null
            // A Kotlin `val Left` resolves to its light getter, `getLeft`.
            val name = member.name?.let { n ->
                if (n.length > 3 && n.startsWith("get") && n[3].isUpperCase()) n.substring(3) else n
            } ?: return null
            val candidate = owner.substringAfterLast('.') + "." + name
            return PHYSICAL_CONSTANTS.keys.firstOrNull { it.equals(candidate, ignoreCase = true) }
        }

        private fun textualConstantKey(node: UQualifiedReferenceExpression): String? {
            val text = node.asSourceString().replace(" ", "")
            return PHYSICAL_CONSTANTS.keys.firstOrNull { text == it || text.endsWith(".$it") }
        }

        /** `params.leftMargin = x` / `params.rightMargin = x`. */
        override fun visitBinaryExpression(node: UBinaryExpression) {
            if (node.operator != UastBinaryOperator.ASSIGN) return
            val target = node.leftOperand
            val name = when (target) {
                is UQualifiedReferenceExpression -> (target.selector as? USimpleNameReferenceExpression)?.identifier
                is USimpleNameReferenceExpression -> target.identifier
                else -> null
            } ?: return
            val logical = PHYSICAL_PROPERTIES[name] ?: return
            context.report(
                ISSUE, node, context.getLocation(node),
                "`$name` is a physical margin; use `$logical` (or `MarginLayoutParams.setMarginStart/End`) so it mirrors in RTL (ENG-41259)."
            )
        }
    }

    override fun getApplicableMethodNames(): List<String> =
        listOf("setPadding", "setMargins", "absolutePadding", "absoluteOffset")

    override fun visitMethodCall(context: JavaContext, node: UCallExpression, method: PsiMethod) {
        when (node.methodName) {
            "absolutePadding", "absoluteOffset" -> {
                if (context.evaluator.getPackage(method)?.qualifiedName?.startsWith("androidx.compose") == true) {
                    context.report(
                        ISSUE, node, context.getLocation(node),
                        "`${node.methodName}` ignores layout direction; use `padding`/`offset`, which mirror in RTL (ENG-41259)."
                    )
                }
            }
            "setPadding", "setMargins" -> {
                val args = node.valueArguments
                if (args.size != 4) return
                // `super.setPadding(left, top, right, bottom)` inside an override is a pass-through,
                // not a layout decision; the override's own body is what gets checked.
                if (node.receiver?.asSourceString()?.trim() == "super") return
                // Named arguments may come in any order: map each argument to its parameter
                // index instead of trusting the call-site order.
                val byIndex = HashMap<Int, UExpression>()
                for ((arg, param) in context.evaluator.computeArgumentMapping(node, method)) {
                    byIndex[method.parameterList.getParameterIndex(param)] = arg
                }
                val left = byIndex[0] ?: args[0]
                val right = byIndex[2] ?: args[2]
                if (isSameValue(left, right) || isWindowInset(left) || isWindowInset(right)) return
                if (keepsCurrentHorizontal(left, right)) return
                val logical = if (node.methodName == "setPadding") "setPaddingRelative" else "marginStart/marginEnd"
                context.report(
                    ISSUE, node, context.getLocation(node),
                    "`${node.methodName}(left, top, right, bottom)` with different left and right values is physical; " +
                        "use `$logical` so it mirrors in RTL (ENG-41259)."
                )
            }
        }
    }

    /**
     * `v.setPadding(v.paddingLeft, top, v.paddingRight, bottom)` only rewrites the vertical
     * values and keeps whatever horizontal padding is already resolved; same for margins.
     */
    private fun keepsCurrentHorizontal(left: UExpression, right: UExpression): Boolean {
        val l = left.asSourceString().replace(" ", "")
        val r = right.asSourceString().replace(" ", "")
        for ((lName, rName) in listOf("paddingLeft" to "paddingRight", "leftMargin" to "rightMargin")) {
            if (l.endsWith(".$lName") && r.endsWith(".$rName") &&
                l.removeSuffix(".$lName") == r.removeSuffix(".$rName")
            ) return true
        }
        return false
    }

    private fun isSameValue(a: UExpression, b: UExpression): Boolean =
        a.asSourceString().replace(" ", "") == b.asSourceString().replace(" ", "")

    /** `systemBars.left`, `insets.getInsets(...).right`: screen-side padding that must stay physical. */
    private fun isWindowInset(e: UExpression): Boolean {
        val text = e.asSourceString().replace(" ", "")
        return (text.endsWith(".left") || text.endsWith(".right")) &&
            (text.contains("inset", ignoreCase = true) || text.contains("systemBars") || text.contains("cutout", ignoreCase = true))
    }

    companion object {
        private val PHYSICAL_ATTRIBUTES: Map<String, String> = mapOf(
            "paddingLeft" to "paddingStart",
            "paddingRight" to "paddingEnd",
            "layout_marginLeft" to "layout_marginStart",
            "layout_marginRight" to "layout_marginEnd",
            "layout_alignParentLeft" to "layout_alignParentStart",
            "layout_alignParentRight" to "layout_alignParentEnd",
            "layout_toLeftOf" to "layout_toStartOf",
            "layout_toRightOf" to "layout_toEndOf",
            "layout_alignLeft" to "layout_alignStart",
            "layout_alignRight" to "layout_alignEnd",
            "drawableLeft" to "drawableStart",
            "drawableRight" to "drawableEnd",
            "layout_goneMarginLeft" to "layout_goneMarginStart",
            "layout_goneMarginRight" to "layout_goneMarginEnd",
            "layout_constraintLeft_toLeftOf" to "layout_constraintStart_toStartOf",
            "layout_constraintLeft_toRightOf" to "layout_constraintStart_toEndOf",
            "layout_constraintRight_toLeftOf" to "layout_constraintEnd_toStartOf",
            "layout_constraintRight_toRightOf" to "layout_constraintEnd_toEndOf",
            "layout_constraintLeft_creator" to "layout_constraintStart_creator",
            "layout_constraintRight_creator" to "layout_constraintEnd_creator",
        )

        private val SYMMETRIC_TWIN: Map<String, String> = mapOf(
            "paddingLeft" to "paddingRight",
            "paddingRight" to "paddingLeft",
            "layout_marginLeft" to "layout_marginRight",
            "layout_marginRight" to "layout_marginLeft",
            "layout_goneMarginLeft" to "layout_goneMarginRight",
            "layout_goneMarginRight" to "layout_goneMarginLeft",
        )

        private val GRAVITY_ATTRIBUTES: Set<String> = setOf("gravity", "layout_gravity", "foregroundGravity")

        private val PHYSICAL_CONSTANTS: Map<String, String> = mapOf(
            "Gravity.LEFT" to "Gravity.START",
            "Gravity.RIGHT" to "Gravity.END",
            "RelativeLayout.ALIGN_PARENT_LEFT" to "RelativeLayout.ALIGN_PARENT_START",
            "RelativeLayout.ALIGN_PARENT_RIGHT" to "RelativeLayout.ALIGN_PARENT_END",
            "RelativeLayout.LEFT_OF" to "RelativeLayout.START_OF",
            "RelativeLayout.RIGHT_OF" to "RelativeLayout.END_OF",
            "RelativeLayout.ALIGN_LEFT" to "RelativeLayout.ALIGN_START",
            "RelativeLayout.ALIGN_RIGHT" to "RelativeLayout.ALIGN_END",
            "AbsoluteAlignment.Left" to "Alignment.Start",
            "AbsoluteAlignment.Right" to "Alignment.End",
            "AbsoluteAlignment.TopLeft" to "Alignment.TopStart",
            "AbsoluteAlignment.TopRight" to "Alignment.TopEnd",
            "AbsoluteAlignment.CenterLeft" to "Alignment.CenterStart",
            "AbsoluteAlignment.CenterRight" to "Alignment.CenterEnd",
            "AbsoluteAlignment.BottomLeft" to "Alignment.BottomStart",
            "AbsoluteAlignment.BottomRight" to "Alignment.BottomEnd",
            "TextAlign.Left" to "TextAlign.Start",
            "TextAlign.Right" to "TextAlign.End",
        )

        private val PHYSICAL_CONSTANT_OWNERS: Set<String> = setOf(
            "android.view.Gravity",
            "android.widget.RelativeLayout",
            "androidx.compose.ui.AbsoluteAlignment",
            "androidx.compose.ui.text.style.TextAlign",
        )

        private val PHYSICAL_PROPERTIES: Map<String, String> = mapOf(
            "leftMargin" to "marginStart",
            "rightMargin" to "marginEnd",
        )

        val ISSUE: Issue = Issue.create(
            id = "RtlPhysicalLayout",
            briefDescription = "Left/right layout code in library sources",
            explanation = """
                UI Kit library code lays out with logical sides (start/end) so that every \
                component mirrors when the kit's direction is right-to-left \
                (`CometChatUIKit.setLayoutDirection(RTL)`, ENG-41326). A physical left/right \
                attribute, gravity, margin, padding or Compose absolute modifier stays put in \
                RTL and regresses the layout. Replace it with the start/end form. Symmetric \
                pairs (same value on both sides) and window-inset padding are allowed.
            """,
            category = Category.RTL,
            priority = 7,
            severity = Severity.ERROR,
            implementation = Implementation(
                RtlPhysicalLayoutDetector::class.java,
                EnumSet.of(Scope.RESOURCE_FILE, Scope.JAVA_FILE),
                Scope.RESOURCE_FILE_SCOPE,
                Scope.JAVA_FILE_SCOPE
            )
        )
    }
}
