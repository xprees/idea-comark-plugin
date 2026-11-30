package cz.xprees.comark.lang

import com.intellij.openapi.application.WriteAction
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiManager
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase

/**
 * Updating a project's dependencies while the IDE runs (`npm install`, `pnpm up`): `package.json` is rewritten, briefly unreadable or
 * without dependencies, and thousands of files under `node_modules` change. Markdown files must end up with the language the final
 * `package.json` gives them, open or not.
 */
class ComarkDependencyUpdateTest : BasePlatformTestCase() {
    private val manifest = """{ "dependencies": { "@nuxt/content": "^3.17.0", "nuxt-studio": "^1.8.2" } }"""

    private fun write(file: VirtualFile, text: String) {
        WriteAction.runAndWait<Throwable> { VfsUtil.saveText(file, text) }
        PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
    }

    private fun languageOf(file: VirtualFile) = PsiManager.getInstance(project).findFile(file)!!.language

    fun testClosedFileParsedDuringTheUpdateBecomesComarkAgain() {
        val pkg = myFixture.addFileToProject("site/package.json", manifest).virtualFile
        val page = myFixture.addFileToProject("site/content/index.md", "# Title\n").virtualFile
        // mid-update: package.json rewritten without the dependencies yet
        write(pkg, "{}")
        val during = PsiManager.getInstance(project).findFile(page)!!
        assertNotSame(ComarkLanguage, during.language)
        // the update finishes
        write(pkg, manifest)
        assertSame(ComarkLanguage, languageOf(page))
        assertNotNull(during) // the stale PSI stays referenced (an index, a search), as in a running IDE
    }

    fun testPackageJsonReplacedAtomically() {
        val pkg = myFixture.addFileToProject("site/package.json", manifest).virtualFile
        val page = myFixture.addFileToProject("site/content/index.md", "# Title\n").virtualFile
        val site = pkg.parent
        // write-file-atomic: the old file goes, the new one appears under the same name
        WriteAction.runAndWait<Throwable> { pkg.delete(this) }
        PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
        val during = PsiManager.getInstance(project).findFile(page)!!
        assertNotSame(ComarkLanguage, during.language)
        WriteAction.runAndWait<Throwable> { VfsUtil.saveText(site.createChildData(this, "package.json"), manifest) }
        PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
        assertSame(ComarkLanguage, languageOf(page))
    }

    fun testLatestNuxtContentAndStudio() {
        // package.json and package-lock.json as npm writes them for @nuxt/content 3.17.0 and nuxt-studio 1.8.2 (comark 0.9.2)
        myFixture.addFileToProject(
            "site/package.json",
            """{"name":"site","private":true,"type":"module","dependencies":{"@nuxt/content":"^3.17.0","better-sqlite3":"^13.2.0","nuxt":"^4.7.0","nuxt-studio":"^1.8.2"}}""",
        )
        myFixture.addFileToProject(
            "site/package-lock.json",
            """
            {
              "name": "site",
              "lockfileVersion": 3,
              "packages": {
                "": { "name": "site", "dependencies": { "@nuxt/content": "^3.17.0", "nuxt": "^4.7.0", "nuxt-studio": "^1.8.2" } },
                "node_modules/@nuxt/content": { "version": "3.17.0" },
                "node_modules/comark": { "version": "0.9.2" },
                "node_modules/nuxt": { "version": "4.7.0" },
                "node_modules/nuxt-studio": { "version": "1.8.2", "dependencies": { "comark": "^0.9.2" } }
              }
            }
            """.trimIndent(),
        )
        val page = myFixture.addFileToProject("site/content/index.md", "# Title\n").virtualFile
        assertSame(ComarkLanguage, languageOf(page))
        val versions = cz.xprees.comark.format.ComarkStudioVersions.getInstance(project)
        val engine = versions.engineFor(page)
        assertEquals(cz.xprees.comark.format.StudioEngine.V1_8_2, engine)
        assertEquals(emptyList<String>(), versions.dependenciesFor(page)!!.mismatches(engine))
    }

    fun testNodeModulesChangesDoNotDropDecisions() {
        myFixture.addFileToProject("site/package.json", manifest)
        val page = myFixture.addFileToProject("site/content/index.md", "# Title\n").virtualFile
        assertSame(ComarkLanguage, languageOf(page))
        val dependency = myFixture.addFileToProject("site/node_modules/@nuxt/content/package.json", """{ "version": "3.16.2" }""").virtualFile
        write(dependency, """{ "version": "3.17.0" }""")
        assertSame(ComarkLanguage, languageOf(page))
    }
}
