package com.shiokara.receiptkakeibo

import com.shiokara.receiptkakeibo.scan.SheetPrompt
import com.shiokara.receiptkakeibo.scan.SkillExport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

class SkillExportTest {
    private val url = "https://docs.google.com/spreadsheets/d/abc123/edit"
    private val instruction = SheetPrompt.build(SheetPrompt.DEFAULT, url)

    @Test
    fun スキルの先頭に名前と説明がある() {
        val lines = SkillExport.skillMarkdown(instruction).lines()
        assertEquals("---", lines[0])
        assertEquals("name: ${SkillExport.SKILL_NAME}", lines[1])
        assertTrue(lines[2].startsWith("description: "))
        assertEquals("---", lines[3])
    }

    @Test
    fun 説明文はスキルの制限に収まる() {
        assertTrue(SkillExport.DESCRIPTION.length <= 1024)
        // YAML の値として崩れないよう、コロンや改行を含めない
        assertFalse(SkillExport.DESCRIPTION.contains(":"))
        assertFalse(SkillExport.DESCRIPTION.contains("\n"))
        assertTrue(Regex("^[a-z0-9-]{1,64}$").matches(SkillExport.SKILL_NAME))
    }

    @Test
    fun スキルにシートのURLとルールが入り共有用の言い回しは直る() {
        val md = SkillExport.skillMarkdown(instruction)
        assertTrue(md.contains(url))
        assertTrue(md.contains("# 記録のルール"))
        assertTrue(md.contains("送られてきたレシートの画像を読み取り"))
        assertFalse(md.contains("このファイルと一緒に添付した"))
    }

    @Test
    fun zipの中はスキル名のフォルダにSKILL_mdが1つ() {
        val out = ByteArrayOutputStream()
        SkillExport.writeZip(out, instruction)
        ZipInputStream(ByteArrayInputStream(out.toByteArray())).use { zip ->
            val entry = zip.nextEntry!!
            assertEquals("${SkillExport.SKILL_NAME}/SKILL.md", entry.name)
            assertEquals(SkillExport.skillMarkdown(instruction), zip.readBytes().toString(Charsets.UTF_8))
            assertNull(zip.nextEntry)
        }
    }
}
