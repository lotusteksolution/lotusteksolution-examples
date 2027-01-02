import {
  BoardSkeleton,
  FiltersSkeleton,
  SummarySkeleton,
} from "@/components/BoardSkeleton";

export default function Loading() {
  return (
    <div className="vstack gap-4">
      <SummarySkeleton />
      <FiltersSkeleton />
      <BoardSkeleton />
    </div>
  );
}
