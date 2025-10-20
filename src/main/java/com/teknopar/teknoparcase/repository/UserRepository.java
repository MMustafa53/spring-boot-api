package com.teknopar.teknoparcase.repository;

import com.teknopar.teknoparcase.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findById(UUID id);
    void deleteById(UUID id);

    Boolean existsById(UUID id);
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);
    /**
     * National ID alanında 'içeren' (LIKE %...%) araması yapar.
     * Örnek: "123" gönderilirse, "12345", "01230", "98123" gibi tüm kayıtları bulur.
     * @param nationalId Aranan TC Kimlik Numarası parçası
     * @return Bulunan kullanıcıların listesi
     */
    List<User> findByNationalIdContaining(String nationalId, PageRequest pageable);

    /**
     * İsim alanında büyük/küçük harf duyarsız 'içeren' (ILIKE %...%) araması yapar.
     * 'Containing' kelimesi LIKE %...% anlamına gelir.
     * 'IgnoreCase' kelimesi ise aramayı case-insensitive (büyük/küçük harf duyarsız) yapar.
     * @param name Aranan isim parçası
     * @return Bulunan kullanıcıların listesi
     */
    List<User> findByFirstNameContainingIgnoreCase(String name, PageRequest pageable);

    /**
     * National ID ve/veya isme göre arama yapar.
     * - nationalId: LIKE ile arama yapar.
     * - name: Büyük/küçük harf duyarsız (ILIKE) arama yapar.
     * Parametrelerden herhangi biri null gelirse, o kriter sorguya dahil edilmez.
     * @param nationalId Aranan TC Kimlik Numarası parçası (isteğe bağlı)
     * @param name Aranan isim parçası (isteğe bağlı)
     * @return Eşleşen kullanıcıların listesi
     */
    @Query("SELECT u FROM User u WHERE " +
            "(:nationalId IS NULL OR u.nationalId LIKE :nationalId%) AND " +
            "(:name IS NULL OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<User> searchByNationalIdAndName(
            @Param("nationalId") String nationalId,
            @Param("name") String name,
            PageRequest pageable);
}
