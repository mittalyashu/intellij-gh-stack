package com.github.mittalyashu.ghstack.cli

import com.intellij.openapi.util.SystemInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermissions

class GhCliArgsTest {
    @Test
    fun checkoutTrunkRunsTheTrunkCommand() {
        assumeTrue("The scripted gh needs a POSIX shell", SystemInfo.isLinux)
        val dir = Files.createTempDirectory("gh-stack-trunk")
        try {
            val gh = dir.resolve("gh")
            Files.writeString(gh, "#!/bin/sh\necho \"$*\"\n")
            Files.setPosixFilePermissions(gh, PosixFilePermissions.fromString("rwxr-xr-x"))
            val runs = mutableListOf<GhCommandRun>()

            val result = GhCli(dir, configuredPath = { gh.toString() }, onCommandRun = { runs += it }).checkoutTrunk()

            assertTrue(result.succeeded)
            assertEquals("stack trunk", result.stdout.trim())
            assertEquals("stack trunk", runs.single().commandLine.substringAfter("gh "))
        } finally {
            dir.toFile().deleteRecursively()
        }
    }

    @Test
    fun initArgsPutTheBaseBeforeTheBranches() {
        assertEquals(
            listOf("stack", "init", "--base", "main", "auth", "api"),
            initStackArgs(listOf("auth", "api"), "main"),
        )
    }

    @Test
    fun initArgsOmitABlankBase() {
        assertEquals(
            listOf("stack", "init", "auth"),
            initStackArgs(listOf("auth"), ""),
        )
    }

    @Test
    fun initArgsWithoutBaseUseTheDefaultTrunk() {
        assertEquals(
            listOf("stack", "init", "auth", "api"),
            initStackArgs(listOf("auth", "api"), null),
        )
    }
}
