package io.github.fiftieshousewife.javaconventions.pmd

import net.sourceforge.pmd.PMDConfiguration
import net.sourceforge.pmd.PmdAnalysis
import net.sourceforge.pmd.lang.document.FileId
import net.sourceforge.pmd.lang.java.JavaLanguageModule
import net.sourceforge.pmd.lang.rule.RuleSet
import net.sourceforge.pmd.lang.rule.RuleSetLoader

/** Runs one of the plugin's PMD rules, from its rule file, on a Java source: the lines it reports. */
object PmdRuns {

    private const val RULES = "io/github/fiftieshousewife/javaconventions"

    fun failing(rule: String, source: String): List<Int> = run("pmd-ruleset.xml", rule, source)

    fun advice(rule: String, source: String): List<Int> = run("pmd-advice.xml", rule, source)

    private fun run(file: String, rule: String, source: String): List<Int> {
        val config = PMDConfiguration().apply {
            setDefaultLanguageVersion(JavaLanguageModule.getInstance().latestVersion)
            isIgnoreIncrementalAnalysis = true
        }
        PmdAnalysis.create(config).use { pmd ->
            val rules = RuleSetLoader.fromPmdConfig(config).loadFromResource("$RULES/$file")
            val found = requireNotNull(rules.getRuleByName(rule)) { "No rule $rule in $file" }
            pmd.addRuleSet(RuleSet.forSingleRule(found))
            pmd.files().addSourceFile(FileId.fromPathLikeString("Sample.java"), source.trimIndent())
            return pmd.performAnalysisAndCollectReport().violations.map { it.beginLine }.sorted()
        }
    }
}
