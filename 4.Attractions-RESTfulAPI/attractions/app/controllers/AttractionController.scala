package controllers
 
import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import models.{Attraction, AttractionForm}
import play.api.data.FormError
import play.api.Logger
 
import services.AttractionService
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future
 
class AttractionController @Inject()(
    cc: ControllerComponents,
    attractionService: AttractionService
) extends AbstractController(cc) {
    val logger = Logger(getClass)
    implicit val attractionFormat = Json.format[Attraction]
 
    def getAll() = Action.async { implicit request: Request[AnyContent] =>
        attractionService.listAllItems map { items => 
          logger.warn("GET request from " +  request.remoteAddress)
          Ok(Json.toJson(items))
        }
      }
     
      def getById(id: Int) = Action.async { implicit request: Request[AnyContent] =>
        attractionService.getItem(id) map { item =>
          Ok(Json.toJson(item))
        }
      }
     
      def add() = Action.async { implicit request: Request[AnyContent] =>
        AttractionForm.form.bindFromRequest.fold(
          // if any error in submitted data
          errorForm => {
            errorForm.errors.foreach(println)
            Future.successful(BadRequest("Error!"))
          },
          data => {
            val newAttractionItem = Attraction(0, data.city, data.attraction, data.attraction_type, data.attraction_reviews_no, data.reviews_no, data.reviews_score, data.latitude, data.longitude)
            attractionService.addItem(newAttractionItem).map( _ => Redirect(routes.AttractionController.getAll))
          })
      }
     
      def update(id: Int) = Action.async { implicit request: Request[AnyContent] =>
        AttractionForm.form.bindFromRequest.fold(
          // if any error in submitted data
          errorForm => {
            errorForm.errors.foreach(println)
            Future.successful(BadRequest("Error!"))
          },
          data => {
            val attractionItem = Attraction(id, data.city, data.attraction, data.attraction_type, data.attraction_reviews_no, data.reviews_no, data.reviews_score, data.latitude, data.longitude)
            attractionService.updateItem(attractionItem).map( _ => Redirect(routes.AttractionController.getAll))
          })
      }
     
      def delete(id: Int) = Action.async { implicit request: Request[AnyContent] =>
        attractionService.deleteItem(id) map { res =>
          Redirect(routes.AttractionController.getAll)
        }
      }
}
