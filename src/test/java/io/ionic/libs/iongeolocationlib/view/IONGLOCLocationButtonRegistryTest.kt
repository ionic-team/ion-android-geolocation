package io.ionic.libs.iongeolocationlib.view

import android.app.Activity
import android.content.Context
import io.ionic.libs.iongeolocationlib.controller.IONGLOCController
import io.ionic.libs.ionnativeislandslib.NativeIsland
import io.ionic.libs.ionnativeislandslib.NativeIslandsRegistry
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test

class IONGLOCLocationButtonRegistryTest {
    private val factories = mutableListOf<(Context, Activity) -> NativeIsland>()

    @Before
    fun setUp() {
        mockkStatic(NativeIslandsRegistry::class)
        every { NativeIslandsRegistry.register(any(), any(), any(), capture(factories)) } just Runs
        every { NativeIslandsRegistry.unregister(any(), any()) } just Runs
    }

    @After
    fun tearDown() {
        unmockkStatic(NativeIslandsRegistry::class)
    }

    @Test
    fun `when the controller that registered unregisters, its factory is removed`() {
        val controller = mockk<IONGLOCController>()

        IONGLOCLocationButtonRegistry.register(controller)
        IONGLOCLocationButtonRegistry.unregister(controller)

        verify(exactly = 1) { NativeIslandsRegistry.unregister("os.locationButton", factories.single()) }
    }

    @Test
    fun `when an earlier controller unregisters, a later registration stays`() {
        val earlier = mockk<IONGLOCController>()
        val later = mockk<IONGLOCController>()

        IONGLOCLocationButtonRegistry.register(earlier)
        IONGLOCLocationButtonRegistry.register(later)
        IONGLOCLocationButtonRegistry.unregister(earlier)

        verify(exactly = 0) { NativeIslandsRegistry.unregister(any(), any()) }
    }
}
