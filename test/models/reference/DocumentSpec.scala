/*
 * Copyright 2024 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package models.reference

import base.SpecBase
import generators.Generators
import models.DocumentType
import models.DocumentType.*
import org.scalacheck.Arbitrary.arbitrary
import org.scalacheck.Gen
import org.scalatestplus.scalacheck.ScalaCheckPropertyChecks
import play.api.libs.json.Json
import uk.gov.hmrc.govukfrontend.views.viewmodels.select.SelectItem

class DocumentSpec extends SpecBase with ScalaCheckPropertyChecks with Generators {

  "referenceDataReads" - {
    "must deserialise json from reference data service" - {
      "when transport" in {
        val json = Json.parse("""
                                | {
                                |  "key" : "code",
                                |  "value" : "description"
                                | }
                                |""".stripMargin)

        json.as[Document](Document.reads(Transport)) mustEqual Document(Transport, "code", "description")
      }

      "when support" in {
        val json = Json.parse("""
                                | {
                                |  "key" : "code",
                                |  "value" : "description"
                                | }
                                |""".stripMargin)

        json.as[Document](Document.reads(Support)) mustEqual Document(Support, "code", "description")
      }

      "when previous" in {
        val json = Json.parse("""
                                | {
                                |  "key" : "code",
                                |  "value" : "description"
                                | }
                                |""".stripMargin)

        json.as[Document](Document.reads(Previous)) mustEqual Document(Previous, "code", "description")
      }

      "when previous export" in {
        val json = Json.parse("""
                                | {
                                |  "key" : "code",
                                |  "value" : "description"
                                | }
                                |""".stripMargin)

        json.as[Document](Document.reads(PreviousExport)) mustEqual Document(PreviousExport, "code", "description")
      }
    }

    "when reading PreviousDocument from mongo" in
      forAll(Gen.alphaNumStr, Gen.alphaNumStr) { (code, description) =>
        val previousDocument = Document(Previous, code, description)
        Json
          .parse(s"""
                    |{
                    |"type": "Previous",
                    |"code" : "$code",
                    |"description": "$description"
                    |}
                    |""".stripMargin)
          .as[Document] mustEqual previousDocument
      }

    "when reading PreviousExport Document from mongo" in
      forAll(Gen.alphaNumStr, Gen.alphaNumStr) { (code, description) =>
        val previousExportDocument = Document(PreviousExport, code, description)
        Json
          .parse(s"""
                    |{
                    |"type": "PreviousExport",
                    |"code" : "$code",
                    |"description": "$description"
                    |}
                    |""".stripMargin)
          .as[Document] mustEqual previousExportDocument
      }

    "when reading SupportDocument from mongo" in
      forAll(Gen.alphaNumStr, Gen.alphaNumStr) { (code, description) =>
        val previousDocument = Document(Support, code, description)
        Json
          .parse(s"""
                    |{
                    |"type": "Support",
                    |"code": "$code",
                    |"description": "$description"
                    |}
                    |""".stripMargin)
          .as[Document] mustEqual previousDocument
      }
    "when reading TransportDocument from mongo" in
      forAll(Gen.alphaNumStr, Gen.alphaNumStr) { (code, description) =>
        val previousDocument = Document(Transport, code, description)
        Json
          .parse(s"""
                    |{
                    |"type": "Transport",
                    |"code" : "$code",
                    |"description": "$description"
                    |}
                    |""".stripMargin)
          .as[Document] mustEqual previousDocument
      }
  }

  "format" - {
    "must deserialise json from mongo" - {
      "when transport" in {
        val json = Json.parse("""
                                |{
                                |  "type" : "Transport",
                                |  "code" : "code",
                                |  "description" : "description"
                                |}
                                |""".stripMargin)

        json.as[Document] mustEqual Document(Transport, "code", "description")
      }

      "when support" in {
        val json = Json.parse("""
                                |{
                                |  "type" : "Support",
                                |  "code" : "code",
                                |  "description" : "description"
                                |}
                                |""".stripMargin)

        json.as[Document] mustEqual Document(Support, "code", "description")
      }

      "when previous" in {
        val json = Json.parse("""
                                |{
                                |  "type" : "Previous",
                                |  "code" : "code",
                                |  "description" : "description"
                                |}
                                |""".stripMargin)

        json.as[Document] mustEqual Document(Previous, "code", "description")
      }
    }

    "must serialise document to json" - {
      "when transport" in {
        val json = Json.parse("""
                                |{
                                |  "type" : "Transport",
                                |  "code" : "code",
                                |  "description" : "description"
                                |}
                                |""".stripMargin)

        Json.toJson(Document(Transport, "code", "description")) mustEqual json
      }

      "when support" in {
        val json = Json.parse("""
                                |{
                                |  "type" : "Support",
                                |  "code" : "code",
                                |  "description" : "description"
                                |}
                                |""".stripMargin)

        Json.toJson(Document(Support, "code", "description")) mustEqual json
      }

      "when previous" in {
        val json = Json.parse("""
                                |{
                                |  "type" : "Previous",
                                |  "code" : "code",
                                |  "description" : "description"
                                |}
                                |""".stripMargin)

        Json.toJson(Document(Previous, "code", "description")) mustEqual json
      }
    }
  }

  "must convert to select item" in
    forAll(arbitrary[DocumentType], Gen.alphaNumStr, Gen.alphaNumStr, arbitrary[Boolean]) {
      (`type`, code, description, selected) =>
        val document = Document(`type`, code, description)
        document.toSelectItem(selected) mustEqual SelectItem(Some(document.toString), document.toString, selected)
    }

  "must format as string" in
    forAll(arbitrary[DocumentType], Gen.alphaNumStr, nonEmptyString) { (`type`, code, description) =>
      val document = Document(`type`, code, description)
      document.toString mustEqual s"${`type`.display} - ($code) $description"
    }

}
