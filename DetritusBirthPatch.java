import org.objectweb.asm.*;
import java.nio.file.*;
public class Patch {
  public static void main(String[] a) throws Exception {
    byte[] in = Files.readAllBytes(Path.of(a[0]));
    ClassReader cr = new ClassReader(in);
    ClassWriter cw = new ClassWriter(0);
    final String self = "net/atired/creaturefeature/entity/DetritusEntity";
    cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
      public MethodVisitor visitMethod(int acc, String n, String d, String s, String[] e) {
        MethodVisitor mv = super.visitMethod(acc, n, d, s, e);
        if (!n.equals("birth")) return mv;
        return new MethodVisitor(Opcodes.ASM9, mv) {
          boolean afterAdd; Label skip = new Label(); boolean done;
          public void visitMethodInsn(int op, String o, String nm, String ds, boolean i) {
            super.visitMethodInsn(op, o, nm, ds, i);
            afterAdd = nm.equals("addFreshEntity");
          }
          public void visitInsn(int op) {
            if (op == Opcodes.POP && afterAdd && !done) {
              super.visitInsn(op);
              super.visitVarInsn(Opcodes.ALOAD, 0);
              super.visitMethodInsn(Opcodes.INVOKEVIRTUAL, self, "getTarget", "()Lnet/minecraft/world/entity/LivingEntity;", false);
              super.visitJumpInsn(Opcodes.IFNULL, skip);
              done = true; afterAdd = false; return;
            }
            if (op == Opcodes.RETURN && done) {
              super.visitLabel(skip);
              super.visitFrame(Opcodes.F_FULL, 3, new Object[]{self, "net/minecraft/server/level/ServerLevel", self}, 0, new Object[0]);
            }
            afterAdd = false;
            super.visitInsn(op);
          }
          public void visitVarInsn(int op, int v) { afterAdd = false; super.visitVarInsn(op, v); }
        };
      }
    }, 0);
    Files.write(Path.of(a[1]), cw.toByteArray());
  }
}
