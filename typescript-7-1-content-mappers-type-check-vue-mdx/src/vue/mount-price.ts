import { createApp } from "vue";
import PriceTag from "./PriceTag.vue";

export function mountPrice(el: Element, cents: number) {
  return createApp(PriceTag, { cents, currency: "USD" }).mount(el);
}
