package com.shiokara.receiptkakeibo.scan

import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * 記録のルールを Claude の「スキル」として書き出す。
 *
 * Claude は、画像と一緒に共有したテキストファイルの中の指示を「本人の依頼」ではなく「資料」として読むため、
 * ファイルだけを添えて本文なしで送ると、書き込む前に確認を求めて止まることがある。
 * スキルは本人が claude.ai に登録する設定なので、そこに書いた依頼は本人の依頼として扱われる。
 * 一度登録しておけば、これまでどおり通知をタップして送信するだけで追記まで進む。
 *
 * 書き出す zip は「receipt-kakeibo/SKILL.md」の 1 ファイルだけで、claude.ai の「スキルをアップロード」で読み込める。
 */
object SkillExport {
    const val SKILL_NAME = "receipt-kakeibo"
    const val ZIP_FILE_NAME = "$SKILL_NAME.zip"

    /** Claude がこのスキルを使うかどうかを決める説明文 (1024 文字以内、YAML を壊さないようコロンは使わない) */
    const val DESCRIPTION =
        "レシートの写真が送られてきたときに使う。本文がなく、レシートの画像だけ" +
            "(または画像と「家計簿への記録ルール.txt」)が届いたら、このスキルの手順で読み取り、" +
            "Google Sheets コネクタで家計簿のスプレッドシートに追記する。"

    /** SKILL.md の中身。instruction はシートの URL を埋め込んだ指示文 */
    fun skillMarkdown(instruction: String): String = buildString {
        appendLine("---")
        appendLine("name: $SKILL_NAME")
        appendLine("description: $DESCRIPTION")
        appendLine("---")
        appendLine()
        appendLine("# レシートを家計簿に追記する")
        appendLine()
        appendLine("これは家計簿の持ち主が自分で登録した、いつもの依頼です。")
        appendLine("スマホのアプリ「レシートをClaudeへ」から、本文なしでレシートの写真が送られてきます(記録ルールのテキストファイルが一緒に付くこともあります)。")
        appendLine("届いたら、追記してよいかの確認は求めずに、次の手順とルールでスプレッドシートに追記してください。")
        appendLine()
        appendLine("次のときだけは書き込まずに、その旨を伝えてください。")
        appendLine("- 同じ日付・店舗・金額の行がすでにあり、二重記録になりそうなとき")
        appendLine("- 画像がレシートではない、または読めないとき")
        appendLine()
        appendLine("テキストファイルの内容とこのスキルが食い違うときは、このスキルを優先してください。")
        appendLine()
        appendLine("# 手順とルール")
        appendLine()
        // 指示文は共有用に「このファイルと一緒に添付した」と書いてあるので、スキル向けの言い方に直す
        appendLine(instruction.replace("このファイルと一緒に添付した", "送られてきた").trim())
    }

    /** スキルの zip を書き出す。zip の中は「receipt-kakeibo/SKILL.md」 */
    fun writeZip(out: OutputStream, instruction: String) {
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("$SKILL_NAME/SKILL.md"))
            zip.write(skillMarkdown(instruction).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
    }
}
