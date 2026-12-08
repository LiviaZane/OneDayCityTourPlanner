package models
import com.google.inject.Inject
import play.api.data.Form
import play.api.data.Forms.mapping
import play.api.data.Forms._
import play.api.db.slick.{DatabaseConfigProvider, HasDatabaseConfigProvider}
import slick.jdbc.JdbcProfile
import scala.concurrent.{ExecutionContext, Future}
import slick.jdbc.MySQLProfile.api._
import play.api.data.format.Formats._


// Model class for attractions table within database
case class Attraction(id: Int, city: String, attraction: String, attraction_type: String, attraction_reviews_no: Int, reviews_no: Int, reviews_score: Double, latitude: Double, longitude: Double)

// Class just for data (without id), needed together with AttractionForm object, to bind data in controller....as form submitted data
case class AttractionFormData(city: String, attraction: String, attraction_type: String, attraction_reviews_no: Int, reviews_no: Int, reviews_score: Double, latitude: Double, longitude: Double)

object AttractionForm {
  val form = Form(
    mapping(
      "city" -> nonEmptyText,
      "attraction" -> nonEmptyText,
      "attraction_type" -> nonEmptyText,
      "attraction_reviews_no" -> number,
      "reviews_no" -> number,
      "reviews_score" -> of(doubleFormat),
      "latitude" -> of(doubleFormat),
      "longitude" -> of(doubleFormat)
    )(AttractionFormData.apply)(AttractionFormData.unapply)
  )
}


// Integrate the model with Slick and provide information for slick to map between class and table. 
class AttractionTableDef(tag: Tag) extends Table[Attraction](tag, "attraction") {
 
  def id = column[Int]("id", O.PrimaryKey, O.AutoInc)   //indicate to Slick that the id column is the primary key and autoincremented by the database
  def city = column[String]("city")
  def attraction = column[String]("attraction")
  def attraction_type = column[String]("attraction_type")
  def attraction_reviews_no = column[Int]("attraction_reviews_no")
  def reviews_no = column[Int]("reviews_no")
  def reviews_score = column[Double]("reviews_score")
  def latitude = column[Double]("latitude")
  def longitude = column[Double]("longitude")
  // override function * which is used by Slick instead of SELECT * FROM.....
  override def * = (id, city, attraction, attraction_type, attraction_reviews_no, reviews_no, reviews_score, latitude, longitude) <> (Attraction.tupled, Attraction.unapply)
}



// Class which inject a database object in a list for Slick and methodes add/delete/update/get_id/getAll 
class AttractionList @Inject()(
    protected val dbConfigProvider: DatabaseConfigProvider
)(implicit executionContext: ExecutionContext)
    extends HasDatabaseConfigProvider[JdbcProfile] {
 
  var attractionList = TableQuery[AttractionTableDef]    //This table query object will map to the table and all queries are done through this object
 
  def add(attractionItem: Attraction): Future[String] = {
    dbConfig.db
      .run(attractionList += attractionItem)
      .map(res => "AttractionItem successfully added")
      .recover {
        case ex: Exception => {
            printf(ex.getMessage())
            ex.getMessage
        }
      }
  }
 
  def delete(id: Int): Future[Int] = {
    dbConfig.db.run(attractionList.filter(_.id === id).delete)
  }
 
  def update(attractionItem: Attraction): Future[Int] = {
    dbConfig.db
      .run(attractionList.filter(_.id === attractionItem.id)
            .map(x => (x.city, x.attraction, x.attraction_type, x.attraction_reviews_no, x.reviews_no, x.reviews_score, x.latitude, x.longitude))
            .update(attractionItem.city, attractionItem.attraction, attractionItem.attraction_type, attractionItem.attraction_reviews_no, attractionItem.reviews_no, attractionItem.reviews_score, attractionItem.latitude, attractionItem.longitude)
      )
  }
 
  def get(id: Int): Future[Option[Attraction]] = {
    dbConfig.db.run(attractionList.filter(_.id === id).result.headOption)
  }
 
  def listAll: Future[Seq[Attraction]] = {
    dbConfig.db.run(attractionList.result)
  }
}
 

