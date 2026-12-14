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

package services

import cats.data.NonEmptySet
import connectors.ReferenceDataConnector
import models.SelectableList
import models.reference.Document
import uk.gov.hmrc.http.HeaderCarrier

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class DocumentsService @Inject() (
    val referenceDataConnector: ReferenceDataConnector
)(implicit val ec: ExecutionContext) {

  def getTransportDocuments(
      attachToAllItems: Boolean
  )(implicit hc: HeaderCarrier): Future[Option[NonEmptySet[Document]]] =
    if (attachToAllItems) {
      referenceDataConnector
        .getTransportDocuments()
        .map(_.resolve())
        .map(Some(_))
    } else Future.successful(None)

  private def getPreviousDocumentExport(
      attachToAllItems: Boolean
  )(implicit hc: HeaderCarrier): Future[Option[NonEmptySet[Document]]] =
    if (attachToAllItems) {
      referenceDataConnector
        .getPreviousDocumentExport()
        .map(_.resolve())
        .map(Some(_))
    } else Future.successful(None)

  def getDocuments(attachToAllItems: Boolean)(implicit hc: HeaderCarrier): Future[SelectableList[Document]] =
    for {
      supportingDocuments    <- referenceDataConnector.getSupportingDocuments().map(_.resolve())
      transportDocuments     <- getTransportDocuments(attachToAllItems)
      previousDocuments      <- referenceDataConnector.getPreviousDocuments().map(_.resolve())
      previousDocumentExport <- getPreviousDocumentExport(attachToAllItems)

      documents =
        List(transportDocuments, previousDocumentExport).flatten
          .foldLeft(supportingDocuments ++ previousDocuments)(_ ++ _)

    } yield SelectableList(documents)

  def getPreviousDocuments()(implicit hc: HeaderCarrier): Future[SelectableList[Document]] =
    referenceDataConnector
      .getPreviousDocuments()
      .map(_.resolve())
      .map(SelectableList(_))

}
