package vn.lien.workers;
import java.math.*;
/** Abstraction and polymorphism: each contract implements its regular salary calculation. */
public abstract class SalaryPolicy {
 protected static BigDecimal money(BigDecimal n){return n.setScale(0,RoundingMode.HALF_UP);}
 public abstract BigDecimal regular(Worker w,BigDecimal days,BigDecimal hours,int products,PaySettings settings);
 public static class Official extends SalaryPolicy {
  @Override public BigDecimal regular(Worker w,BigDecimal days,BigDecimal hours,int products,PaySettings s){return money(w.baseSalary.multiply(days).divide(s.standardDays,8,RoundingMode.HALF_UP));}
 }
 public static class Temporary extends SalaryPolicy {
  @Override public BigDecimal regular(Worker w,BigDecimal days,BigDecimal hours,int products,PaySettings s){return money(hours.multiply(w.hourlyRate));}
 }
 public static class Product extends SalaryPolicy {
  @Override public BigDecimal regular(Worker w,BigDecimal days,BigDecimal hours,int products,PaySettings s){return money(w.productRate.multiply(BigDecimal.valueOf(products)));}
 }
 public static class Manager extends SalaryPolicy {
  @Override public BigDecimal regular(Worker w,BigDecimal days,BigDecimal hours,int products,PaySettings s){return money(w.baseSalary.add(w.kpiBonus));}
 }
 public static SalaryPolicy create(String type){return switch(type){case "OFFICIAL"->new Official();case "TEMPORARY"->new Temporary();case "PRODUCT"->new Product();case "MANAGER"->new Manager();default->throw new IllegalArgumentException("Loại hợp đồng không hợp lệ");};}
}
