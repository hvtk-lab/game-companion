package hvtk.guide.ui

import kotlinx.browser.document
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLImageElement
import org.w3c.dom.asList
import org.w3c.dom.events.MouseEvent

class ImageLightbox {
    fun bind() {
        val dialog = document.querySelector("dialog") as HTMLElement
        val zoom = dialog.querySelector(".zoom")!!
        val image = dialog.querySelector("img") as HTMLImageElement
        val links = document.querySelectorAll("figure a").asList().map { it as HTMLElement }

        for (link in links) {
            link.addEventListener("click", { event ->
                val click = event as MouseEvent
                if (!click.ctrlKey && !click.metaKey && dialog.asDynamic().showModal != null) {
                    click.preventDefault()
                    image.src = (link as HTMLAnchorElement).href
                    image.alt = (link.querySelector("img") as HTMLImageElement).alt
                    dialog.asDynamic().showModal()
                }
            })
        }

        zoom.addEventListener("click", {
            it.stopPropagation()
            val full = zoom.getAttribute("aria-pressed") != "true"
            zoom.setAttribute("aria-pressed", full.toString())
            if (full) {
                dialog.scrollLeft = (dialog.scrollWidth - dialog.clientWidth) / 2.0
                dialog.scrollTop = (dialog.scrollHeight - dialog.clientHeight) / 2.0
            }
        })

        dialog.addEventListener("close", { zoom.setAttribute("aria-pressed", "false") })
        dialog.addEventListener("click", { dialog.asDynamic().close() })
    }
}
