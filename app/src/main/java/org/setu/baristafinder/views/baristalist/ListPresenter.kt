package org.setu.baristafinder.views.baristalist

import android.content.Intent
import org.setu.baristafinder.main.AppData
import org.setu.baristafinder.models.BaristaModel
import org.setu.baristafinder.views.barista.AddEditActivity
import org.setu.baristafinder.views.home.MainActivity
import org.setu.baristafinder.views.map.MapListActivity

// Presenter for the saved list screen: reads/changes the store and tells the view which baristas to show.
class ListPresenter(private val view: ListActivity) {

    private val app: AppData = view.application as AppData

    fun loadBaristas() { // called on start or resume
        view.showBaristas(app.baristaStore.findAll())
    }

    // run string query search to filter Baristas
    fun doSearch(text: String) {
        if (text.isEmpty()) {
            loadBaristas() // normal
            return
        }
        val bl = ArrayList<BaristaModel>()
        for (b in app.baristaStore.findAll()) {
            if (b.name.contains(text, ignoreCase = true)) {
                bl.add(b)
            }
        }
        view.showBaristas(bl)
    }

    // Edit Activity
    fun doEditBarista(barista: BaristaModel) {
        val intent =
            Intent(view, AddEditActivity::class.java)

        intent.putExtra("id", barista.id)

        view.startActivity(intent)
    }

    // do delete, called by confirm dialog
    fun doDeleteBarista(barista: BaristaModel) {
        app.baristaStore.delete(barista.id)
        loadBaristas()
    }

    // button for quickly making data
    fun doCreateSampleData() {
        app.baristaStore.create(BaristaModel(
            name="Tina's Cantina",
            address="52 Foylewood Business Park,\nBallybrack, Co. Waterlow\nWQS 98LP",
            //description="A local cafe with a wide drink selection and delicious freshly-made lunch items",
            x=52.654230617782346,y=-7.248479418225116
        ))
        app.baristaStore.create(BaristaModel(
            name="Coffee Joe",
            address="Upper John Street,\nCillcomer, Co. Waterlow\nWQS 5GH2",
            //description="Branch of the Coffee Joe company. Includes the famous Joe's Blend bean option, and a drive-thru",
            x=52.261831535997935,y=-7.115615965321
        ))
        app.baristaStore.create(BaristaModel(
            name="Beanright",
            address="Ponberry Shopping Center,\nWaterlow, Co. Waterlow",
            //description="Branch of the Coffee Joe company. Includes the famous Joe's Blend bean option, and a drive-thru",
            x=52.260343265920,y=-7.1096793725589
        ))
        loadBaristas()
    }

    // navigation (return button + bottom bar)
    fun doOpenHome() {
        view.startActivity(Intent(view, MainActivity::class.java))
    }

    fun doOpenAdd() {
        view.startActivity(Intent(view, AddEditActivity::class.java))
    }

    fun doOpenMap() {
        view.startActivity(Intent(view, MapListActivity::class.java))
    }
}
