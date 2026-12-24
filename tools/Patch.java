import java.nio.file.*;
import jdk.internal.org.objectweb.asm.*;
/**
 * ModelBuilder: texturize chama MuzzleFix.apply antes de gerar as texturas.
 * O Draconato nao passa por texturize, entao DragonbornModel.build chama apply ao terminar.
 */
public class Patch {
  public static void main(String[] a) throws Exception {
    patch(a[0] + "/ModelBuilder.class", a[1] + "/ModelBuilder.class", "texturize", false);
    patch(a[0] + "/DragonbornModel.class", a[1] + "/DragonbornModel.class", "build", true);
  }
  static void patch(String in, String dst, String method, boolean dragon) throws Exception {
    byte[] b = Files.readAllBytes(Path.of(in));
    int major = b[7]; b[7] = 65;
    ClassReader r = new ClassReader(b);
    ClassWriter w = new ClassWriter(r, ClassWriter.COMPUTE_MAXS);
    int[] hits = {0};
    r.accept(new ClassVisitor(Opcodes.ASM9, w) {
      public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] e) {
        MethodVisitor mv = super.visitMethod(acc, n, d, s, e);
        if (!n.equals(method)) return mv;
        hits[0]++;
        return new MethodVisitor(Opcodes.ASM9, mv) {
          public void visitCode() {
            super.visitCode();
            if (dragon) return;
            for (int i = 0; i < 3; i++) super.visitVarInsn(Opcodes.ALOAD, i);
            call(d);
          }
          public void visitInsn(int op) {
            if (dragon && op == Opcodes.RETURN) {
              super.visitVarInsn(Opcodes.ALOAD, 0);
              super.visitLdcInsn("dragonborn");
              super.visitVarInsn(Opcodes.ALOAD, 1);
              call("(Lbr/vharok/model/ModelBuilder$Model;Ljava/lang/String;[I)V");
            }
            super.visitInsn(op);
          }
          private void call(String desc) {
            super.visitMethodInsn(Opcodes.INVOKESTATIC, "br/vharok/model/MuzzleFix", "apply", desc, false);
          }
        };
      }
    }, 0);
    if (hits[0] != 1) throw new IllegalStateException(method + ": " + hits[0]);
    byte[] out = w.toByteArray(); out[7] = (byte) major;
    Files.write(Path.of(dst), out);
  }
}
