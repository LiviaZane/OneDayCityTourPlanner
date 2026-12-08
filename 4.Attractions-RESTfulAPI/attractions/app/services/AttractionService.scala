package services
 
import com.google.inject.Inject
import models.{Attraction, AttractionList}
 
import scala.concurrent.Future
 
class AttractionService @Inject() (items: AttractionList) {
 
  def addItem(item: Attraction): Future[String] = {
    items.add(item)
  }
 
  def deleteItem(id: Int): Future[Int] = {
    items.delete(id)
  }
 
  def updateItem(item: Attraction): Future[Int] = {
    items.update(item)
  }
 
  def getItem(id: Int): Future[Option[Attraction]] = {
    items.get(id)
  }
 
  def listAllItems: Future[Seq[Attraction]] = {
    items.listAll
  }
}