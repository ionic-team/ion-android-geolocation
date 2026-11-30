package io.ionic.libs.iongeolocationlib.view

import android.app.Activity
import android.content.Context
import io.ionic.libs.iongeolocationlib.controller.IONGLOCController
import io.ionic.libs.iongeolocationlib.model.IONGLOCLocationResult
import io.ionic.libs.ionnativeislandslib.NativeIsland
import io.ionic.libs.ionnativeislandslib.NativeIslandAccessibility
import io.ionic.libs.ionnativeislandslib.NativeIslandsRegistry

/** Registers the location button island. */
object IONGLOCLocationButtonRegistry {
    private const val COMPONENT_NAME = "os.locationButton"

    private class Registration(
        val controller: IONGLOCController,
        val factory: (Context, Activity) -> NativeIsland,
    )

    private var registered: Registration? = null

    @JvmStatic
    @Synchronized
    fun register(
        controller: IONGLOCController,
        errorCodeMapper: ((Throwable) -> String?)? = null,
        positionMapper: ((IONGLOCLocationResult) -> Map<String, Any?>)? = null,
    ) {
        val factory: (Context, Activity) -> NativeIsland = { _, activity ->
            IONGLOCLocationButtonIsland(activity, controller, errorCodeMapper, positionMapper)
        }
        NativeIslandsRegistry.register(
            componentName = COMPONENT_NAME,
            accessibility = NativeIslandAccessibility.NATIVE,
            requiresUnobscuredSurface = requiresUnobscuredSurface(),
            factory = factory,
        )
        registered = Registration(controller, factory)
    }

    /**
     * Removes the button [controller] registered, unless another controller registered it since.
     * The host plugin calls it when it is destroyed, so the registry no longer holds onto it.
     */
    @JvmStatic
    @Synchronized
    fun unregister(controller: IONGLOCController) {
        val registration = registered?.takeIf { it.controller === controller } ?: return
        NativeIslandsRegistry.unregister(COMPONENT_NAME, registration.factory)
        registered = null
    }

    @JvmStatic
    fun requiresUnobscuredSurface(): Boolean =
        IONGLOCLocationButtonIsland.requiresUnobscuredSurface()
}
