package io.github.fiftieshousewife.javaconventions

import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.FieldVisitor
import org.objectweb.asm.Handle
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import java.io.File

/** Compiled classes, read with ASM: what each declares, and what it uses. */
internal object ClassFiles {

    private const val API = Opcodes.ASM9
    private const val MAIN_DESCRIPTOR = "([Ljava/lang/String;)V"
    private val NAME_END = setOf(';'.code, '<'.code, '$'.code, '.'.code, '['.code)

    /** A method or field: its name, descriptor and access flags, and for a field whether javac copies its value. */
    class Member(val name: String, val descriptor: String, val access: Int, val isConstant: Boolean = false) {
        val isPublic get() = access and Opcodes.ACC_PUBLIC != 0
        val isStatic get() = access and Opcodes.ACC_STATIC != 0
        val isGenerated get() = access and (Opcodes.ACC_SYNTHETIC or Opcodes.ACC_BRIDGE) != 0
        val isMain get() = name == "main" && descriptor == MAIN_DESCRIPTOR
    }

    /** A class by its internal name (`com/example/Box`), with its supertypes and members. */
    class Compiled(val name: String, val access: Int, val superName: String?, val interfaces: List<String>) {
        val methods = mutableListOf<Member>()
        val fields = mutableListOf<Member>()
        val packageName get() = name.substringBeforeLast('/', "")
        val supertypes get() = listOfNotNull(superName) + interfaces
        val isPublic get() = access and Opcodes.ACC_PUBLIC != 0
        val isInterface get() = access and Opcodes.ACC_INTERFACE != 0
        val isRecord get() = superName == "java/lang/Record"
        val isEnum get() = access and Opcodes.ACC_ENUM != 0
        val isLaunchable get() = methods.any { it.isMain }

        fun declares(name: String, descriptor: String) =
            (methods + fields).any { it.name == name && it.descriptor == descriptor }
    }

    /** A method called, or field read or written, by the class declaring it and its name and descriptor. */
    data class Use(val owner: String, val name: String, val descriptor: String)

    fun read(file: File): Compiled {
        lateinit var compiled: Compiled
        ClassReader(file.readBytes()).accept(object : ClassVisitor(API) {
            override fun visit(
                version: Int, access: Int, name: String, signature: String?, superName: String?,
                interfaces: Array<String>?,
            ) {
                compiled = Compiled(name, access, superName, interfaces?.toList().orEmpty())
            }

            override fun visitMethod(
                access: Int, name: String, descriptor: String, signature: String?, exceptions: Array<String>?,
            ): MethodVisitor? {
                compiled.methods += Member(name, descriptor, access)
                return null
            }

            override fun visitField(
                access: Int, name: String, descriptor: String, signature: String?, value: Any?,
            ): FieldVisitor? {
                compiled.fields += Member(name, descriptor, access, isConstant = value != null)
                return null
            }
        }, ClassReader.SKIP_CODE or ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
        return compiled
    }

    /** The methods a class calls, the fields it reads and writes, and the methods its lambdas and references name. */
    fun usesIn(file: File): List<Use> {
        val uses = mutableListOf<Use>()
        val methodVisitor = object : MethodVisitor(API) {
            override fun visitMethodInsn(
                opcode: Int, owner: String, name: String, descriptor: String, isInterface: Boolean,
            ) {
                uses += Use(owner, name, descriptor)
            }

            override fun visitFieldInsn(opcode: Int, owner: String, name: String, descriptor: String) {
                uses += Use(owner, name, descriptor)
            }

            override fun visitInvokeDynamicInsn(name: String, descriptor: String, handle: Handle, vararg args: Any?) {
                args.filterIsInstance<Handle>().forEach { uses += Use(it.owner, it.name, it.desc) }
            }
        }
        ClassReader(file.readBytes()).accept(object : ClassVisitor(API) {
            override fun visitMethod(
                access: Int, name: String, descriptor: String, signature: String?, exceptions: Array<String>?,
            ): MethodVisitor = methodVisitor
        }, ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
        return uses
    }

    /** Whether a class file names a type anywhere: its internal name, followed by something that ends a name. */
    fun mentions(bytes: ByteArray, name: String): Boolean {
        val target = name.toByteArray()
        return (0..bytes.size - target.size).any { start ->
            target.indices.all { bytes[start + it] == target[it] } &&
                bytes.getOrNull(start + target.size)?.toInt().let { it == null || it in NAME_END || it < ' '.code }
        }
    }
}
