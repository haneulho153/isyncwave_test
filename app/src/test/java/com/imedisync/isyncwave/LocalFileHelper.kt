package com.imedisync.isyncwave

import java.io.File

class LocalFileHelper {

    companion object {
        fun fileFromPath(obj: Any, fileName: String): File {
            val classLoader = obj.javaClass.classLoader
            val resource = classLoader.getResource(fileName)
            return File(resource.path)
        }

        fun makeTemporaryFile(fileName: String): File {
            val path = System.getProperty("java.io.tmpdir")
            val file = File(path, fileName)
            if (file.exists()) {
                file.delete()
            }
            file.createNewFile()
            return file
        }
    }
}