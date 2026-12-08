package hexdebug.utils

import java.io.File
import java.nio.file.FileSystems
import java.nio.file.Files
import java.util.jar.Attributes
import java.util.jar.Manifest
import kotlin.io.path.*

fun stripModuleInfo(jar: File) {
    FileSystems.newFileSystem(jar.toPath()).use { fs ->
        val manifestPath = fs.getPath("/META-INF/MANIFEST.MF")
        val manifest = manifestPath.inputStream().use { Manifest(it) }
        manifest.mainAttributes.remove(Attributes.Name.MULTI_RELEASE)
        manifestPath.outputStream().use { manifest.write(it) }

        val versions = fs.getPath("/META-INF/versions")
        if (versions.exists()) {
            // delete children before their parent directories
            Files.walk(versions).use { paths ->
                paths.sorted(Comparator.reverseOrder()).forEach { it.deleteExisting() }
            }
        }

        // editing a signed jar invalidates its signature, so remove the signature files
        fs.getPath("/META-INF").listDirectoryEntries("*.{SF,RSA,DSA,EC}")
            .forEach { it.deleteExisting() }
    }
}
